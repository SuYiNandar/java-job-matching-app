package com.portfolio.jobmatching.security;

import at.favre.lib.crypto.bcrypt.BCrypt;

public final class PasswordHasher {
  public String hash(char[] password) {
    return BCrypt.withDefaults().hashToString(12, password);
  }

  public boolean verify(char[] password, String hash) {
    return hash != null && BCrypt.verifyer().verify(password, hash).verified;
  }
}
