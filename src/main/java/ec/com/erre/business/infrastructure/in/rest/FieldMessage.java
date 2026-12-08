package ec.com.erre.business.infrastructure.in.rest;

/** One invalid field and what is wrong with it, in Spanish (contract: {@code Problem.errors}). */
record FieldMessage(String field, String message) {}
