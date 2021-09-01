package com.linkeo.si.gestusr.utils;

public enum MailTemplate {

    MAIL_ARRIVAL_FR("[MGU%s] Création d'un nouveau collaborateur", "Nous vous informons que %s %s vient d'être enregistré(e) dans le LDAP, Jira et CRM avec les identifiants suivants : \nLogin : %s \nMot de passe : %s \n\nCordialement,\n\nL'équipe support"),
    MAIL_ARRIVAL_EN("[MGU%s] Creation of a new collaborator", "We inform you that %s %s has just been registered in the LDAP, Jira and CRM with the following identifiers: \nLogin : %s \nPassword : %s \n\nCordially, \n\nThe support team"),
    MAIL_ARRIVAL_STANDBY("[MGU%s] Déclarations d'arrivée à valider", "Des déclarations d'arrivée sont en attente de validation.\nCliquer sur le lien suivant pour y accéder :\n\n%s \n\nCordialement."),
    MAIL_GROUP_OPTIMAIL_ASSOC("[MGU] Associer un compte mail aux groupes Optimail", "Nous vous informons que le compte mail de %s %s (%s) a bien été créé. Le compte doit maintenant être associé aux groupes dans Optimail. \n\nCordialement. "),
    MAIL_DEPARTURE_FR("Départ d'un collaborateur", "Nous vous informons du départ prochain de Linkeo de %s %s à compter du %s.\nLes accès seront coupés au lendemain de la date de départ. \n\nCordialement,\n\nL'équipe RH"),
    MAIL_DEPARTURE_EN("Departure of a collaborator", "Please be advised of Linkeo's upcoming departure from %s %s as of %s. \nAccess will be cut off the day after the departure date. \n\nSincerely, \n\nThe HR team"),
    MAIL_REGISTRATION_FR("Enregistrement d'un collaborateur", "Nous vous informons que %s %s vient d'être enregistré(e) au poste de %s . \n\nVoici quelques informations complémentaires : \n\nAdresse : %s %s, %s \nTéléphone personnel : %s \nEmail personnel : %s \nEmail Linkeo : %s \nRégion : %s \nArrivée prévue : %s \n\nCordialement, \n\nL'équipe support"),
    MAIL_REGISTRATION_EN("Registration of a collaborator", "We inform you that %s %s has just been registered as %s . \n\nHere is some additional information: \n\nAddress: %s %s, %s \nPersonal phone: %s \nPersonal email: %s \nLinkeo email: %s \nRegion: %s \nExpected arrival: %s \n\nSincerely, \n\nThe support team"),
    MAIL_GROUP_OPTIMAIL_DESASSOC("Désassocier un compte mail aux groupes Optimail", "Suite au départ de %s %s (%s) , le compte mail doit être retiré des groupes et être placé dans le groupe DEPART. \n\nCordialement."),
    MAIL_UPDATE_EFFECTIVE("[MGU%s] Modification d'un collaborateur", "Nous vous informons que les modifications demandées concernant %s %s sont maintenant effectives dans LDAP, Jira et CRM. \n\nCordialement.");
    private String subject;
    private String msgBody;

    MailTemplate(String subject, String msgBody) {
        this.subject = subject;
        this.msgBody = msgBody;
    }

    public String subject() {
        return subject;
    }

    public String msgBody() {
        return msgBody;
    }
}
