// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.exception;

/**
 * Contract for exceptions that can contribute extra, human-readable context to a message.
 *
 * <p>{@link #resolve(Throwable)} walks an exception's cause and suppressed chain and concatenates
 * the additional info of every exception implementing this interface.</p>
 */
public interface AdditionalInfoException {

    /**
     * Returns the additional information contributed by this exception.
     *
     * @return the additional info, or {@code null} when there is none
     */
    String getAdditionalInfo();

    /**
     * Collects the additional info of the given throwable and its cause/suppressed chain.
     *
     * @param t the throwable to inspect; may be {@code null}
     * @return the concatenated additional info separated by blank lines, or {@code null} when no
     *         exception in the chain provides any
     */
    static String resolve(Throwable t) {
        if (t == null) {
            return null;
        }

        StringBuilder sb = new StringBuilder();
        resolve(t, sb);
        return sb.isEmpty() ? null : sb.toString();
    }

    /**
     * Recursively collects the additional info of {@code t}, its cause, and its suppressed
     * exceptions into {@code sb}.
     *
     * @param t  the throwable to inspect; may be {@code null}
     * @param sb the buffer to append to
     */
    static void resolve(Throwable t, StringBuilder sb) {
        if (t == null) {
            return;
        }

        if (t instanceof AdditionalInfoException a) {
            String i = a.getAdditionalInfo();
            if (i != null) {
                sb.append(sb.isEmpty() ? "" : "\n\n").append(i);
            }
        }
        resolve(t.getCause(), sb);
        Throwable[] s = t.getSuppressed();
        if (s != null) {
            for (Throwable tmp : s) {
                resolve(tmp, sb);
            }
        }
    }
}
