package com.einvoice.adapter.client;

import com.einvoice.adapter.event.SubmissionResultEvent.Outcome;
import com.einvoice.adapter.exception.AuthorityUnavailableException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

@Component
public class AuthorityClient
{

	private final RestClient restClient;
	private final ObjectMapper mapper;

	public AuthorityClient(RestClient authorityRestClient, ObjectMapper mapper)
	{
		this.restClient = authorityRestClient;
		this.mapper = mapper;
	}

	/**
	 * Returns ACCEPTED or REJECTED. Throws AuthorityUnavailableException for anything that is
	 * not the invoice's fault (timeout, connection error, 5xx, 429, 401, ...).
	 */
	public AuthorityResponse submit(String document, String idempotencyKey)
	{
		try
		{
			return restClient.post()
				.uri("/invoices")
				.contentType(MediaType.APPLICATION_XML)
				.header("Idempotency-Key", idempotencyKey)
				.body(document)
				.exchange((request, response) ->
					toResponse(response.getStatusCode().value(), response.bodyTo(String.class)));
		}
		catch(ResourceAccessException e)
		{
			throw new AuthorityUnavailableException("Authority unreachable or timed out: " + e.getMessage(), e);
		}
	}

	private AuthorityResponse toResponse(int status, String body) throws IOException
	{
		if(status >= 200 && status < 300)
		{
			String reference = text(body, "reference");
			if(reference == null)
			{
				throw new AuthorityUnavailableException("HTTP " + status + " without a reference");
			}
			return new AuthorityResponse(Outcome.ACCEPTED, status, reference, null);
		}
		if(status == 400 || status == 422)
		{
			return new AuthorityResponse(Outcome.REJECTED, status, null, abbreviate(body));
		}
		throw new AuthorityUnavailableException("Authority returned HTTP " + status);
	}

	private String text(String body, String field) throws IOException
	{
		if(body == null || body.isBlank())
		{
			return null;
		}
		JsonNode node = mapper.readTree(body).get(field);
		return node == null || node.isNull() ? null : node.asText();
	}

	private String abbreviate(String body)
	{
		if(body == null)
		{
			return "Rejected by authority";
		}
		return body.length() <= 500 ? body : body.substring(0, 500);
	}
}