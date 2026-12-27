package simplylegacy.companion;

/** Stops the server. Running on with half of the changes could damage the world. */
final class CompanionError extends Error {
   CompanionError(String reason, Throwable cause) {
      super("Legacy4J Companion stopped the server to protect the world: " + reason
         + ". The installed Legacy4J version probably needs a newer companion. Go back to the last working Legacy4J version, "
         + "or remove both mods.", cause);
   }
}
