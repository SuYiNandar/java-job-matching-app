package com.portfolio.jobmatching.model;

/** Authenticated identity; deliberately contains no password material. */
public record User(long id, String fullname, String username, String email) {}
