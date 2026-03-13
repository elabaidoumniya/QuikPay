package oi.hamadeni.quikpay.bean;

import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import java.io.Serializable;

@Named("authBean")
@SessionScoped
public class AuthBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private String email = "";
    private String password = "";
    private String erreur = "";

    public String login() {
        if ("admin@quikpay.ma".equals(email) && "admin123".equals(password)) {
            return "/admin/dashboard?faces-redirect=true";
        }
        if ("rh@quikpay.ma".equals(email) && "rh123".equals(password)) {
            return "/rh/dashboard?faces-redirect=true";
        }
        erreur = "Email ou mot de passe incorrect.";
        return null;
    }

    public String logout() {
        FacesContext.getCurrentInstance()
                .getExternalContext().invalidateSession();
        return "/login?faces-redirect=true";
    }

    public String getEmail()           { return email; }
    public void setEmail(String e)     { this.email = e; }
    public String getPassword()        { return password; }
    public void setPassword(String p)  { this.password = p; }
    public String getErreur()          { return erreur; }
}