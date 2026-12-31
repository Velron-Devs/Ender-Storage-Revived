package velrondevs.endersolutions.lib.quack.annotation;

import javax.annotation.Nonnull;
import javax.annotation.meta.TypeQualifierDefault;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Nonnull
@Retention (RetentionPolicy.RUNTIME)
@TypeQualifierDefault ({ElementType.METHOD, ElementType.FIELD, ElementType.PARAMETER})
public @interface NonNullApi {
}
