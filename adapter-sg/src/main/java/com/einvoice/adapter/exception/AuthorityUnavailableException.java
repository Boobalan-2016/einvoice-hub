package com.einvoice.adapter.exception;

/**
 * The authority is unreachable, slow, or returned a server-side error. It is temporary, so retry is safe.
 */
public class AuthorityUnavailableException extends RuntimeException
{
	public AuthorityUnavailableException(String message)
	{
		super(message);
	}

	public AuthorityUnavailableException(String message, Throwable cause)
	{
		super(message, cause);
	}
}