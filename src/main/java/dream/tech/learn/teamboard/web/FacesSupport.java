package dream.tech.learn.teamboard.web;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;

import java.io.IOException;
import java.io.UncheckedIOException;

/** Small helpers shared by the backing beans. */
final class FacesSupport {

    private FacesSupport() {
    }

    /** A page-level message that survives a redirect (stored in the Flash scope). */
    static void infoAfterRedirect(String text) {
        FacesContext ctx = FacesContext.getCurrentInstance();
        ctx.getExternalContext().getFlash().setKeepMessages(true);
        ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, text, null));
    }

    /** A page-level error message shown by h:messages. */
    static void error(String text) {
        fieldError(null, text);
    }

    /** An error shown next to one field, by its client id, e.g. "projectForm:key". */
    static void fieldError(String clientId, String text) {
        FacesContext.getCurrentInstance()
                    .addMessage(clientId, new FacesMessage(FacesMessage.SEVERITY_ERROR, text, null));
    }

    /** Ends the request with HTTP 404. Call from an f:viewAction. */
    static void notFound() {
        FacesContext ctx = FacesContext.getCurrentInstance();
        ExternalContext ext = ctx.getExternalContext();
        try {
            ext.responseSendError(404, "Not found");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        ctx.responseComplete();
    }
}
