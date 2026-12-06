package com.einvoice.adapter.client;

import com.einvoice.adapter.event.SubmissionResultEvent.Outcome;

/**
 * Outcome is ACCEPTED or REJECTED. Temporary failures are signalled by an exception instead.
 */
public record AuthorityResponse(Outcome outcome, int httpStatus, String reference, String message)
{
}