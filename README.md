# TP 4 RAG — Web de Hafidi

Chat JSF sur Payara 7, Java 25, Jakarta EE 11 et LangChain4j. Définir `GEMINI_KEY` avant de démarrer le serveur. Construire le projet avec `mvn package` et déployer `target/tp4-web-hafidi-1.0-SNAPSHOT.war`.

Le service indexe les supports `rag.pdf` et `ml.pdf` avec un modèle d’embeddings local. Il route chaque question vers le support pertinent et reformule les questions de suivi en tenant compte de la conversation. Les lignes « Sources du RAG » donnent le nom des fichiers consultés.

Après un changement de code, redémarrer le domaine Payara avant de redéployer si le chargeur Java indique qu’une bibliothèque native d’embeddings est déjà chargée.

## Exemple avec le rôle Assistant

- « Qu'est-ce que le fine-tuning ? »
- « Dans le support, à quoi c'est comparé ? »
- « D'après le support Machine learning, qu'est-ce que l'apprentissage supervisé ? »

[Énoncé du TP 4](http://richard.grin.free.fr/emsi/rabat-ia/tp/tp4-rag/index.html)
