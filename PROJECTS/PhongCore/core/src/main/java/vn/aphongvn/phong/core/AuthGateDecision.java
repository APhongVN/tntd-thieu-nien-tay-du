package vn.aphongvn.phong.core;

final class AuthGateDecision { private AuthGateDecision() {} static boolean authenticated(boolean required, boolean providerAvailable, Boolean apiResult) { if (!required) return true; return providerAvailable && Boolean.TRUE.equals(apiResult); } }
