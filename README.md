MGU -- Module de Gestion des Utilisateurs
==========

# Doc
...

> :warning: **ATTENTION !!!**
> Hibernate est utilisée de façon un peu étrange dans ce projet. Un bon refactoring serait nécessaire...

# Technologies utilisées
Java 7, Hibernate, Tapestry 5.3

# Build
Pour compiler les sources et construire le fichier war :
```
mvn clean package
```
ou pour, en plus, déployer le war sur archiva :
```
mvn clean deploy
```

# Déploiement
## en local
- Déployer l'application sur tomcat, à partir d'intellij.
- Se rendre sur `http://localhost:8080/mgu/`

## sur it
- Se connecter en SSH sur la machine :
```
ssh si-mgu.linkeo.it
```

- **Méthode simplifiée, par script**
```
install-mgu.sh http://archiva.linkeo.com:8080/archiva/repository/snapshots/com/linkeo/si/mgu/X.Y.Z/mgu-X.Y.Z.war
```
Le script s'occupe de télécharger l'archive war, d'arrêter le serveur tomcat, changer le lien symbolique, supprimer les répertoires, relancer le serveur.

- **Méthode manuelle**
1. Télécharger l'archive war depuis archiva :
```
cd /var/lib/tomcat
wget http://archiva.linkeo.com:8080/archiva/repository/snapshots/com/linkeo/si/mgu/X.Y.Z/mgu-X.Y.Z.war
```
2. Arrêter le serveur :
```
sudo /etc/init.d/tomcat7 stop
```
3. Changer le lien symbolique :
```
ln -sf mgu-X.Y.Z.war mgu.war
```
4. Supprimer le répertoire de l'app :
```
cd /var/lib/tomcat/webapps
sudo rm -rf mgu/ ../work/Catalina/localhost/mgu/
```
5. Redémarrer le serveur :
```
sudo /etc/init.d/tomcat7 start
```

Une fois le serveur redémarré, aller sur http://si.linkeo.it/mgu/

Répertoires utiles sur la vm :
- `${catalina.home}` = `/var/lib/tomcat/` : /logs /webapps /work /lib /conf /shared /temp
- `/etc/init.d/tomcat7` : script de démarrage de tomcat


## en prod
idem qu'en `it`, sauf que la machine est `si-mgu.linkeo.intra`.

*NB: le script est aussi disponible en prod. Il signalera que l'installation va se faire en production et demandera confirmation.*
