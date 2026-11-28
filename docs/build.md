 ca.cvm.taskflow:TaskFlow-Groupe22:jar:1.0
 +- ch.qos.logback:logback-classic:jar:1.5.18:compile
 |  +- ch.qos.logback:logback-core:jar:1.5.18:compile
 |  \- org.slf4j:slf4j-api:jar:2.0.17:compile
 \- org.apache.poi:poi-ooxml:jar:5.4.1:compile
    +- org.apache.poi:poi:jar:5.4.1:compile
    |  +- commons-codec:commons-codec:jar:1.18.0:compile
    |  +- org.apache.commons:commons-math3:jar:3.6.1:compile
    |  \- com.zaxxer:SparseBitSet:jar:1.3:compile
    +- org.apache.poi:poi-ooxml-lite:jar:5.4.1:compile
    +- org.apache.xmlbeans:xmlbeans:jar:5.3.0:compile
    +- org.apache.commons:commons-compress:jar:1.27.1:compile
    |  \- org.apache.commons:commons-lang3:jar:3.16.0:compile
    +- com.github.virtuald:curvesapi:jar:1.08:compile
    +- org.apache.logging.log4j:log4j-api:jar:2.24.3:compile
    \- org.apache.commons:commons-collections4:jar:4.4:compile

# Dépendances Maven
## Dépendances directes

Le projet utilise les dépendances directes suivantes :

- ch.qos.logback:logback-classic:1.5.18
- org.apache.poi:poi-ooxml:5.4.1

## Dépendances transitives

Maven a téléchargé automatiquement plusieurs dépendances transitives :

- logback-core
- slf4j-api
- poi
- poi-ooxml-lite
- xmlbeans
- commons-compress
- commons-io
- commons-codec
- commons-collections4
- commons-lang3
- log4j-api
- curvesapi
- SparseBitSet

## Exemple de dépendance transitive

La bibliothèque logback-classic dépend de slf4j-api. Même si slf4j-api n'a pas été ajoutée directement dans le pom.xml, Maven l'a téléchargée automatiquement.

## Justification des versions

- Logback 1.5.18 a été choisie parce qu'il s'agit d'une version stable et récente.
- Apache POI 5.4.1 a été choisie parce qu'il s'agit d'une version stable et récente.
- Aucune version alpha, bêta, RC ou SNAPSHOT n'a été utilisée.