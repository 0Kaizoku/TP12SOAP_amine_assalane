# TP — Service SOAP avec Apache CXF

Projet Maven monomodule `soap-cxf-service`, en Java 17, sans Spring Boot ni serveur externe. Apache CXF 4.1.4 utilise les annotations `jakarta.*` et un serveur HTTP Jetty embarqué.

## Objectifs

- Définir le contrat SOAP `HelloService` et son implémentation `HelloServiceImpl`.
- Sérialiser un objet `Person` en XML avec JAXB.
- Publier le service et son contrat WSDL sur le port 8080.
- Consommer les deux opérations depuis un client Java CXF.
- Protéger un second endpoint avec WS-Security UsernameToken (PasswordDigest).

## Prérequis

- JDK 17 ou supérieur (pas uniquement un JRE).
- Apache Maven 3.9 ou supérieur.
- Connexion Internet pour télécharger les dépendances lors du premier build.
- Port TCP 8080 disponible.

Vérifier dans PowerShell ou un terminal :

```sh
java -version
mvn -version
```

Décompresser le ZIP, ouvrir le dossier `soap-cxf-service` dans IntelliJ IDEA, Eclipse ou VS Code comme projet Maven (sélectionner `pom.xml`). Toutes les commandes ci-dessous sont à exécuter dans le dossier qui contient `pom.xml`.

## 1. Compiler et tester

```sh
mvn clean package
```

Cette commande compile le projet et exécute six tests JUnit, dont quatre tests d'intégration démarrant un serveur local sur un port disponible. Le JAR produit dans `target/` ne contient pas toutes les dépendances : utiliser `mvn exec:java` pour l'exécuter.

## 2. Démarrer le serveur

Dans un premier terminal :

```sh
mvn exec:java
```

Laisser ce terminal ouvert. Le serveur publie les deux adresses suivantes :

| Endpoint | Adresse SOAP | WSDL |
| --- | --- | --- |
| Public | http://localhost:8080/services/hello | http://localhost:8080/services/hello?wsdl |
| Protégé | http://localhost:8080/services/hello-secure | http://localhost:8080/services/hello-secure?wsdl |

Ouvrir le WSDL dans le navigateur pour visualiser les opérations, les types XML et les adresses. La consultation du WSDL reste publique : c'est l'invocation SOAP de l'endpoint sécurisé qui exige une authentification. Arrêter le serveur avec Ctrl+C.

## 3. Exécuter le client Java

Dans un second terminal, depuis le même dossier :

```sh
mvn exec:java "-Dexec.mainClass=com.example.soap.client.SoapClient" "-Dexec.args=public"
```

Résultat attendu (hors journaux Maven et CXF) :

```text
Bonjour, Etudiant !
Person : Etudiant, 22 ans
```

Pour appeler le service protégé :

```sh
mvn exec:java "-Dexec.mainClass=com.example.soap.client.SoapClient" "-Dexec.args=secure"
```

Le même résultat est attendu. Identifiants de démonstration : utilisateur `student`, mot de passe `soap123`.

Pour vérifier le rejet d'un appel sans authentification ou avec un mauvais mot de passe :

```sh
mvn exec:java "-Dexec.mainClass=com.example.soap.client.SoapClient" "-Dexec.args=unauthenticated"
mvn exec:java "-Dexec.mainClass=com.example.soap.client.SoapClient" "-Dexec.args=wrong-password"
```

Ces deux commandes doivent échouer avec une faute SOAP de sécurité. Un BUILD FAILURE est donc attendu pour ces deux appels négatifs. Les tests JUnit vérifient automatiquement ces cas.

## 4. Tester avec SoapUI ou curl

Dans SoapUI : File > New SOAP Project, puis utiliser le WSDL public comme Initial WSDL. Exécuter `sayHello` ou `getPerson`. Pour tester l'autre endpoint, importer son WSDL et ajouter un en-tête WS-Security UsernameToken de type PasswordDigest avec les identifiants ci-dessus. Le client Java est la méthode la plus simple pour la démonstration sécurisée car il génère le nonce et la date de création automatiquement.

Exemple de requête SOAP 1.1 (également disponible dans `examples/sayHello.xml`) :

```xml
<soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/"
               xmlns:hel="http://example.com/hello">
  <soap:Header/>
  <soap:Body>
    <hel:sayHello>
      <name>Etudiant</name>
    </hel:sayHello>
  </soap:Body>
</soap:Envelope>
```

Dans PowerShell :

```powershell
curl.exe -H "Content-Type: text/xml; charset=utf-8" --data-binary "@examples/sayHello.xml" "http://localhost:8080/services/hello"
curl.exe -H "Content-Type: text/xml; charset=utf-8" --data-binary "@examples/getPerson.xml" "http://localhost:8080/services/hello"
```

Sur Linux/macOS, remplacer `curl.exe` par `curl`. La réponse de `getPerson` contient les champs XML `name` et `age`.

## 5. Architecture et rôle des classes

```text
soap-cxf-service/
├── pom.xml
├── README.md
├── examples/
│   ├── sayHello.xml
│   └── getPerson.xml
└── src/
    ├── main/java/com/example/soap/
    │   ├── model/Person.java
    │   ├── service/HelloService.java
    │   ├── service/HelloServiceImpl.java
    │   ├── security/PasswordCallback.java
    │   ├── server/SoapServer.java
    │   └── client/SoapClient.java
    └── test/java/com/example/soap/
        ├── HelloServiceTest.java
        └── SoapEndpointTest.java
```

| Élément | Rôle |
| --- | --- |
| `HelloService` | Interface JAX-WS ; définit les opérations `sayHello` et `getPerson` et leurs paramètres. |
| `HelloServiceImpl` | Implémente les opérations métier. |
| `Person` | Modèle Java annoté JAXB ; conversion Java ↔ XML. |
| `SoapServer` | Publie les deux endpoints CXF via Jetty. |
| `PasswordCallback` | Fournit à WSS4J le mot de passe associé à l'utilisateur. |
| `SoapClient` | Crée un proxy JAX-WS pour invoquer les opérations à distance. |

Flux : client Java → message SOAP/XML → Jetty/CXF → (contrôle WS-Security pour le service protégé) → HelloServiceImpl → réponse SOAP/XML → client Java.

## 6. Sécurité

Le mécanisme retenu est WS-Security UsernameToken avec PasswordDigest. Le client ajoute un en-tête de sécurité SOAP au moyen de `WSS4JOutInterceptor` ; le serveur protégé vérifie cet en-tête avec `WSS4JInInterceptor` et le callback. Un digest utilise notamment un nonce et une date de création. Ce mécanisme authentifie le client mais ne chiffre ni ne signe le contenu SOAP. L'exemple utilise HTTP local ; en production, employer HTTPS/TLS, des secrets robustes et une gestion appropriée des identités, et choisir une version CXF maintenue et corrigée.

Les identifiants de démonstration peuvent être remplacés par les variables d'environnement `SOAP_USERNAME` et `SOAP_PASSWORD`. Sous PowerShell, avant le lancement du serveur et du client (dans chacun des terminaux) :

```powershell
$env:SOAP_USERNAME = "student"
$env:SOAP_PASSWORD = "mon-secret-de-test"
```

Ne pas utiliser les identifiants de démonstration en production. La configuration WS-Security est programmatique ; aucune assertion WS-SecurityPolicy n'est ajoutée au WSDL.

## 7. Captures à réaliser pour le rendu du TP

1. Arborescence du projet et `pom.xml` dans l'IDE.
2. Serveur démarré et WSDL public affiché dans le navigateur.
3. Client public et client sécurisé affichant leurs résultats.
4. Rejet d'une requête sans jeton ou avec un mot de passe erroné.
5. Résultats de `mvn clean package` avec le bilan JUnit.

## Références

- Apache CXF 4.1.4 : https://cxf.apache.org/cxf-414-release-notes.html
- Maven et CXF : https://cxf.apache.org/docs/using-cxf-with-maven.html
- WS-Security : https://cxf.apache.org/docs/ws-security.html

## État de validation

Les fichiers source, le POM, les exemples XML et les tests sont fournis. Le build et les appels HTTP n'ont pas pu être exécutés dans l'environnement de préparation : Maven n'y est pas installé et Maven Central n'est pas accessible. Les sorties indiquées dans ce guide sont les résultats attendus, et non des résultats de tests déjà observés.
