package dream.tech.learn.teamboard.web;

import dream.tech.learn.teamboard.domain.User;
import dream.tech.learn.teamboard.service.UserService;
import jakarta.enterprise.context.Dependent;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.ConverterException;
import jakarta.faces.convert.FacesConverter;
import jakarta.inject.Inject;

/**
 * Turns a User into its id for an HTML option value, and back again on submit.
 * forClass makes Faces use it for every User-typed input; managed = true asks Faces to get it from
 * CDI, so @Inject works. @Dependent is what makes the class a CDI bean in the first place: with
 * the default "annotated" bean discovery, @FacesConverter alone does not.
 */
@Dependent
@FacesConverter(forClass = User.class, managed = true)
public class UserConverter implements Converter<User> {

    @Inject
    UserService users;

    @Override
    public String getAsString(FacesContext context, UIComponent component, User user) {
        return user == null || user.getId() == null ? "" : user.getId().toString();
    }

    @Override
    public User getAsObject(FacesContext context, UIComponent component, String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return users.findById(Long.valueOf(value))
                        .orElseThrow(() -> new ConverterException("Unknown user"));
        } catch (NumberFormatException e) {
            throw new ConverterException("Unknown user", e);
        }
    }
}
