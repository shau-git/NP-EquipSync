package NP_FYP.EquipSync.common.swagger;

import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@ApiResponse(
        description = "INTERNAL SERVER ERROR",
        responseCode = "500",
        content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                        value = """
                                {
                                     "message": "Internal Server Error",
                                     "code": "INTERNAL_EXCEPTION",
                                     "validationErrors": null
                                 }
                                """
                )
        )
)
// custom annotation for Api response internal server error to reduce boilerplate code
public @interface ApiResponseInternalServerError {
}

/*
1. @Target({ElementType.METHOD, ElementType.TYPE})
Defines where you are allowed to apply your custom annotation in Java code:
    - ElementType.METHOD — You can put it on methods (for example, controller methods or interface endpoint methods).
    - ElementType.TYPE — You can put it on classes, interfaces, or enums (for example, an entire controller class or interface).
If you only want it on methods, you can write @Target(ElementType.METHOD). If you put it on a class and ElementType.TYPE is missing, the Java compiler rejects it.


2. @Retention(RetentionPolicy.RUNTIME)
Defines how long the annotation stays available after compilation:
    - RetentionPolicy.RUNTIME — Kept in the compiled .class bytecode and accessible at runtime via Java reflection.
This is required for annotations read by Spring or Springdoc OpenAPI while the application runs. By contrast, SOURCE is discarded by the compiler, and CLASS stays in the bytecode but isn't exposed to runtime reflection.
*/