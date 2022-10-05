package com.linkeo.si.gestusr.utils;

public enum MailTemplate {

    MAIL_ARRIVAL_FR("[MGU%s] Création d'un nouveau collaborateur", "Nous vous informons que %s %s vient d'être enregistré(e) dans le LDAP, Jira et CRM avec les identifiants suivants : \nLogin : %s \nMot de passe : %s \n\nCordialement,\n\nL'équipe support"),
    MAIL_ARRIVAL_EN("[MGU%s] Creation of a new collaborator", "We inform you that %s %s has just been registered in the LDAP, Jira and CRM with the following identifiers: \nLogin : %s \nPassword : %s \n\nCordially, \n\nThe support team"),
    MAIL_ARRIVAL_STANDBY("[MGU%s] Déclarations d'arrivée à valider", "Des déclarations d'arrivée sont en attente de validation.\nCliquer sur le lien suivant pour y accéder :\n\n%s \n\nCordialement."),
    MAIL_GROUP_OPTIMAIL_ASSOC("[MGU] Associer un compte mail aux groupes Optimail", "Nous vous informons que le compte mail de %s %s (%s) a bien été créé et associée aux groupes dans Optimail. \n\nCordialement. "),
    MAIL_DEPARTURE_FR("Départ d'un collaborateur", "Nous vous informons du départ prochain de Linkeo de %s %s à compter du %s.\nLes accès seront coupés au lendemain de la date de départ. \n\nCordialement,\n\nL'équipe Support"),
    MAIL_DEPARTURE_EN("Departure of a collaborator", "Please be advised of Linkeo's upcoming departure from %s %s as of %s. \nAccess will be cut off the day after the departure date. \n\nSincerely, \n\nThe Support team"),
    MAIL_REGISTRATION_FR("Enregistrement d'un collaborateur", "Nous vous informons que %s %s vient d'être enregistré(e) au poste de %s . \n\nVoici quelques informations complémentaires : \n\nAdresse : %s %s, %s \nTéléphone personnel : %s \nEmail personnel : %s \nEmail Linkeo : %s \nRégion : %s \nArrivée prévue : %s \n\nCordialement, \n\nL'équipe support"),
    MAIL_REGISTRATION_EN("Registration of a collaborator", "We inform you that %s %s has just been registered as %s . \n\nHere is some additional information: \n\nAddress: %s %s, %s \nPersonal phone: %s \nPersonal email: %s \nLinkeo email: %s \nRegion: %s \nExpected arrival: %s \n\nSincerely, \n\nThe support team"),
    MAIL_GROUP_OPTIMAIL_DESASSOC("Désassocier un compte mail aux groupes Optimail", "Suite au départ de %s %s (%s) , le compte mail a été retiré des groupes et placé dans le groupe DEPART. \n\nCordialement."),
    MAIL_UPDATE_EFFECTIVE("[MGU%s] Modification d'un collaborateur", "Nous vous informons que les modifications demandées concernant %s %s sont maintenant effectives dans LDAP, Jira et CRM. \n\nCordialement."),
    MAIL_VACATION_WITH_RSP_FR("", "Bonjour !\n\nNous vous informons que %s %s ne fait plus partie de la société Linkeo. Afin que votre requête soit traitée dans les meilleurs délais, nous transférons votre email à son responsable, %s %s. Vous pouvez également le contacter quand vous le souhaitez au %s ou %s. \n\nTrès bonne journée à vous,\nL'équipe Linkeo"),
    MAIL_VACATION_WITHOUT_RSP_FR("", "Bonjour !\n\nNous vous informons que %s %s ne fait plus partie de la société Linkeo. Afin que votre requête soit traitée dans les meilleurs délais, nous transférons votre email au Service Client Linkeo. Vous pouvez également les contacter quand vous le souhaitez au 09.72.67.01.67 ou service@linkeo.com. \n\nTrès bonne journée à vous,\nL'équipe Linkeo"),
    MAIL_VACATION_WITH_RSP_EN("", "Hello !\n\nWe inform you that %s %s is no longer part of the Linkeo company. To ensure that your request is processed as quickly as possible, we forward your email to his manager, %s %s. You can also contact him whenever you want at %s or %s. \n\nHave a great day,\nThe Linkeo Team"),
    MAIL_VACATION_WITHOUT_RSP_EN("", "Hello !\n\nWe inform you that %s %s is no longer part of the Linkeo company. To ensure that your request is processed as quickly as possible, we forward your email to Linkeo Customer Service. You can also contact them whenever you want at 09.72.67.01.67 or service@linkeo.com. \n\nHave a great day,\nThe Linkeo Team"),
    MAIL_SENDING_ACCESS_FR("Support Technique Linkeo : vos identifiants de connexion", "<html>" +
            "<head>" +
            "<style type=\"text/css\">table{width: 942pt; border-collapse: collapse;} th{color:white;width: 80pt;border-width: 1pt 1pt 2.25pt;border-style: solid solid double;border-color: windowtext windowtext white;background: rgb(22,101,196);padding: 0cm 3.5pt;height: 27pt;} td{width: 80pt;border-right: 1pt solid windowtext;border-bottom: 1pt solid windowtext;border-left: 1pt solid windowtext;border-top: none;padding: 0cm 3.5pt;height: 27pt;} </style>" +
            "</head>" +
            "<body>" +
            "<p> Bonjour %s %s, </p>" +
            "<p>C'est avec plaisir que nous vous souhaitons la bienvenue au sein de Linkeo. </p>" +
            "<p>Vous trouverez ci-dessous des informations importantes pour accéder au système informatique pour bien démarrer : </p>" +
            "<ul><li>Votre adresse électronique est %s. Vous pouvez accéder à votre courrier électronique lorsque vous êtes hors du bureau en vous connectant à cette URL https://mail.linkeo.com à l'aide des identifiants de connexion fournies ci-dessous.</li></ul>" +
            "<p>Voici vos identifiants personnels : </p>" +
            "<table>" +
            "<thead>" +
            "<tr><th>App / Service</th> <th>Lien</th> <th>Login / Nom d'utilisateur</th> <th>Mot de passe</th> <th>Remarques</th> </tr>" +
            "</thead>" +
            "<tbody>" +
            "<tr><td><b>Portail SI</b></td><td>http://si.linkeo.com</td><td>%s</td><td>%s</td><td>Accès aux applis Linkeo (CRM, APC, Wiki, etc)</td></tr>" +
            "<tr><td><b>Webmail</b></td><td>https://mail.linkeo.com</td><td>%s</td><td>%s</td><td>Accès courriel via le navigateur</td></tr>" +
            "</tbody>" +
            "</table>" +
            "<p><b>Pour des raisons de sécurité : </b></p>" +
            "<ul>" +
            "<li>Ne partagez jamais votre mot de passe et ne le laissez pas dans un endroit visible. Si vous pensez que votre mot de passe a été compromis, vous pouvez en demander un nouveau au support informatique.</li>" +
            "<li>Au bureau, verrouillez toujours votre session avant de laisser votre ordinateur portable sans surveillance. </li>" +
            "<li>En dehors du bureau, ne laissez jamais votre ordinateur portable dans votre voiture ou n'importe où sans surveillance, à la vue de tous. Il est préférable de prendre l'ordinateur portable avec vous ! </li>" +
            "</ul>" +
            "%s" +
            "<p>N'hésitez pas à nous solliciter si vous avez besoin d'une assistance technique ou si vous avez une question relative à l'informatique.</p>" +
            "Cordialement, <br> L'équipe support" +
            "</body></html>"
    ),
    MAIL_SENDING_ACCESS_EN("Linkeo Technical Support: your login details", "<html>" +
            "<head>" +
            "<style type=\"text/css\">table{width: 942pt; border-collapse: collapse;} th{color:white;width: 80pt;border-width: 1pt 1pt 2.25pt;border-style: solid solid double;border-color: windowtext windowtext white;background: rgb(22,101,196);padding: 0cm 3.5pt;height: 27pt;} td{width: 80pt;border-right: 1pt solid windowtext;border-bottom: 1pt solid windowtext;border-left: 1pt solid windowtext;border-top: none;padding: 0cm 3.5pt;height: 27pt;} </style>" +
            "</head>" +
            "<body>" +
            "<p> Hello %s %s, </p>" +
            "<p>It is with pleasure that we welcome you to Linkeo. </p>" +
            "<p>Below you will find important information on how to access the computer system to get started: </p>" +
            "<ul><li>Your email address is %s. You can access your email when you are out of the office by logging into this URL https://mail.linkeo.com using the login credentials provided below.</li></ul>" +
            "<p>Here are your personal identifiers : </p>" +
            "<table>" +
            "<thead>" +
            "<tr><th>App / Service</th> <th>Link</th> <th>Login / User name</th> <th>Password</th> <th>Remarks</th> </tr>" +
            "</thead>" +
            "<tbody>" +
            "<tr><td><b>Portal SI</b></td><td>http://si.linkeo.com</td><td>%s</td><td>%s</td><td>Access to Linkeo applications (CRM, APC, Wiki, etc)</td></tr>" +
            "<tr><td><b>Webmail</b></td><td>https://mail.linkeo.com</td><td>%s</td><td>%s</td><td>Email access via the browser</td></tr>" +
            "</tbody>" +
            "</table>" +
            "<p><b>For safety reasons : </b></p>" +
            "<ul>" +
            "<li>Never share your password or leave it in a visible location. If you think your password has been compromised, you can request a new one from IT support.</li>" +
            "<li>In the office, always lock your session before leaving your laptop unattended. </li>" +
            "<li>Outside the office, never leave your laptop in your car or anywhere unattended, in plain sight. It's best to take the laptop with you! </li>" +
            "</ul>" +
            "%s" +
            "<p>Do not hesitate to contact us if you need technical assistance or if you have a computer-related question.</p>" +
            "Sincerely, <br> The Support Team" +
            "</body></html>"),
    MAIL_SENDING_ACCESS_FR_MU("<p>Voici quelques informations que vous devez savoir à propos du Support Technique :</p>" +
            "<ul>" +
            "<li>Pour vos demandes merci de voir avec votre responsable qui fera un mail au service technique.</li>" +
            "<li>Le support technique est disponible du lundi au vendredi de 5:00 am à 9:00 pm du dernier dimanche d'octobre au dernier dimanche de mars. </li>" +
            "<li>Le support technique est disponible du lundi au vendredi de 5:00 am à 8:00 pm du dernier dimanche de mars au dernier dimanche d'octobre. </li> " +
            "</ul>"),
    MAIL_SENDING_ACCESS_FR_FR("<p>Voici quelques informations que vous devez savoir à propos du Support Technique :</p>" +
            "<ul>" +
            "<li>Pour vos demandes merci de voir avec votre responsable qui fera un mail au service technique.</li>" +
            "<li>Le support technique est disponible du lundi au vendredi de 9:00 am à 18:00 pm.</li>" +
            "</ul>"),
    MAIL_SENDING_ACCESS_FR_MG("<p>Voici quelques informations que vous devez savoir à propos du Support Technique :</p>" +
            "<ul>" +
            "<li>Pour vos demandes merci de voir avec votre responsable qui fera un mail au service technique. </li>" +
            "<li>Le support technique est disponible du lundi au vendredi de 8h30 à 17h30. </li> " +
            "</ul>"),
    MAIL_SENDING_ACCESS_FR_CA("<p>Voici quelques informations que vous devez savoir à propos du Support Technique :</p>" +
            "<ul>" +
            "<li>Toutes les demandes faites au support technique doivent faire l'objet d'un ticket. Pour ouvrir un ticket, il suffit d'aller sur le lien https://linkeo-gc.atlassian.net/servicedesk/customer/portal/14. " +
            "Vous devrez créer un compte pour la première fois. Veuillez svp vous assurer d'utiliser votre adresse courriel Linkeo lorsque vous créer le compte. Les demandes faites par téléphone ou par messagerie instantanée " +
            "ne seront pas prises en compte s'il n'y a pas de ticket. </li>" +
            "<li>Le support technique est disponible du lundi au vendredi de 8h30 à 17h30. </li> " +
            "<li>Les membres de l'équipe du support IT sont principalement hors site. Si une intervention physique est nécessaire, veuillez en informer votre responsable. Nous ferons tout notre possible pour que votre ordinateur ou " +
            "téléphone portable soit réparé ou remplacé.</li>" +
            "</ul>" +
            "<p>Enfin, permettez-moi de vous présenter les membres de l'équipe du département informatique :</p>" +
            "<ul>" +
            "<li><b>Fabrice Martin:</b> Chef de projets TI / Administrateur systèmes & réseaux (basé à Montréal, Canada).</li>" +
            "<li><b>Jean-Bertrand Baijoo (JB):</b> Technicien Helpdesk (basé à l'île Maurice) - Contact principal pour le support technique.</li>" +
            "<li><b>Stéphano Duval:</b> Technicien Helpdesk (basé à l'île Maurice) - Remplaçant en cas d'absence de JB.</li>" +
            "</ul>"),
    MAIL_SENDING_ACCESS_EN_US("<p>Here is some information you should know about Technical Support:</p>" +
            "<ul>" +
            "<li>All requests made to technical support must be logged in a ticket. To open a ticket, simply go to https://linkeo-gc.atlassian.net/servicedesk/customer/portal/14. " +
            "You will need to create an account the first time. Please be sure to use your Linkeo email address when creating the account. Requests made by phone or instant messaging " +
            "will not be considered if there is no ticket.</li>" +
            "<li>Technical support is available Monday to Friday from 8:30am to 5:30pm.</li>" +
            "<li>IT support team members are primarily off-site. If physical intervention is required, please inform your manager. We will do our best to get your computer or cell phone " +
            "repaired or replaced.</li>" +
            "</ul>" +
            "<p>Finally, let me introduce the members of the IT department team :</p>" +
            "<ul>" +
            "<li><b>Fabrice Martin:</b> IT Project Manager / System & Network Administrator (based in Montreal, Canada).</li>" +
            "<li><b>Jean-Bertrand Baijoo (JB):</b> Helpdesk Technician (based in Mauritius) - Main contact for technical support.</li>" +
            "<li><b>Stéphano Duval:</b> Helpdesk technician (based in Mauritius) - Replacement in case of absence of JB.</li>" +
            "</ul>"),
    MAIL_SENDING_ACCESS_EN_CA("<p>Here is some information you should know about Technical Support:</p>" +
            "<ul>" +
            "<li>All requests made to technical support must be logged in a ticket. To open a ticket, simply go to https://linkeo-gc.atlassian.net/servicedesk/customer/portal/14. " +
            "You will need to create an account the first time. Please be sure to use your Linkeo email address when creating the account. Requests made by phone or instant messaging " +
            "will not be considered if there is no ticket.</li>" +
            "<li>Technical support is available Monday to Friday from 8:30am to 5:30pm.</li>" +
            "<li>IT support team members are primarily off-site. If physical intervention is required, please inform your manager. We will do our best to get your computer or cell phone " +
            "repaired or replaced.</li>" +
            "</ul>" +
            "<p>Finally, let me introduce the members of the IT department team :</p>" +
            "<ul>" +
            "<li><b>Fabrice Martin:</b> IT Project Manager / System & Network Administrator (based in Montreal, Canada).</li>" +
            "<li><b>Jean-Bertrand Baijoo (JB):</b> Helpdesk Technician (based in Mauritius) - Main contact for technical support.</li>" +
            "<li><b>Stéphano Duval:</b> Helpdesk technician (based in Mauritius) - Replacement in case of absence of JB.</li>" +
            "</ul>"),
    MAIL_SENDING_ACCESS_EN_AU("<p>Here is some information you should know about Technical Support:</p>" +
            "<ul>" +
            "<li>For all your requests, please send an email to the following address: support@linkeo.com.au</li>" +
            "<li>Do not communicate the technical support address to customers.</li>" +
            "<li>Technical support is available Monday to Friday from 12:00am to 5:30pm from the first Sunday in October to the first Sunday in April.</li>" +
            "<li>Technical support is available Monday to Friday from 12:00am to 5:30pm from the first Sunday in April to the first Sunday in October.</li>" +
            "<li>IT support team members are primarily off-site. If physical intervention is required, please inform your manager. " +
            "We will do our best to get your computer or cell phone repaired or replaced.</li>" +
            "</ul>" +
            "<p>Finally, let me introduce the members of the IT department team :</p>" +
            "<ul>" +
            "<li><b>Emmanuel Calisse :</b> Helpdesk Technician (based in Mauritius) - Main contact for technical support.</li>" +
            "</ul>");
    private String subject;
    private String msgBody;

    MailTemplate(String subject, String msgBody) {
        this.subject = subject;
        this.msgBody = msgBody;
    }

    MailTemplate(String msgBody) {
        this.msgBody = msgBody;
    }

    public String subject() {
        return subject;
    }

    public String msgBody() {
        return msgBody;
    }
}
