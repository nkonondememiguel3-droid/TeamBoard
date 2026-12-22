package dream.tech.learn.teamboard.domain.validation;

/**
 * Validation group for rules that apply only when something is first created.
 * Constraints in this group are not checked by JPA on persist/update (JPA uses the Default group);
 * the issue form asks for this group explicitly with f:validateBean.
 */
public interface OnCreate {
}
