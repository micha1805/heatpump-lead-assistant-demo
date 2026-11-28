package be.warmtewerk.demo.web;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class QuoteForm {

    @NotBlank(message = "{form.name.required}")
    @Size(max = 80, message = "{form.name.size}")
    private String name = "";

    @NotBlank(message = "{form.email.required}")
    @Email(message = "{form.email.invalid}")
    @Size(max = 120, message = "{form.email.invalid}")
    private String email = "";

    @Size(max = 40, message = "{form.phone.size}")
    private String phone = "";

    @NotBlank(message = "{form.postcode.required}")
    @Pattern(regexp = "\\d{4}", message = "{form.postcode.invalid}")
    private String postcode = "";

    @NotBlank(message = "{form.municipality.required}")
    @Size(max = 80, message = "{form.municipality.size}")
    private String municipality = "";

    @NotBlank(message = "{form.message.required}")
    @Size(max = 2000, message = "{form.message.size}")
    private String message = "";

    @NotBlank(message = "{form.language.invalid}")
    @Pattern(regexp = "nl|fr", message = "{form.language.invalid}")
    private String preferredLanguage = "nl";

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPostcode() {
        return postcode;
    }

    public void setPostcode(String postcode) {
        this.postcode = postcode;
    }

    public String getMunicipality() {
        return municipality;
    }

    public void setMunicipality(String municipality) {
        this.municipality = municipality;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getPreferredLanguage() {
        return preferredLanguage;
    }

    public void setPreferredLanguage(String preferredLanguage) {
        this.preferredLanguage = preferredLanguage;
    }
}
