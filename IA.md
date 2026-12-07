# Utilisation de l’IA — TP 4 Web

## 1. Reformulation d’une question de suivi

- **Problème rencontré** — Après une question sur le fine-tuning, la relance « Dans le support, à quoi c’est comparé ? » ne précise pas le sujet à rechercher.
- **Raison de l’utilisation de l’IA** — J’avais demandé à l’IA d’intégrer la reformulation et de la vérifier dans une conversation Web.
- **Prompt utilisé** — reformule et cerifie le sujet.
- **Réponse de l’IA** — L’IA a ajouté `CompressingQueryTransformer` avant le routeur. Dans l’essai sur Payara, le chat a compris que la relance portait toujours sur le fine-tuning. Il a consulté `rag.pdf` et répondu que le cours le comparait notamment au RAG.
- **Ce que j’ai appris** — L’historique permet de reformuler une relance en une question compréhensible par le routeur et par le moteur de recherche dans les PDF.

## 3. Redéploiement de l’application sur Payara

- **Problème rencontré** — Le WAR compilait, mais le redéploiement à chaud échouait. Payara signalait que la bibliothèque native `libwinpthread-1.dll`, utilisée par le modèle d’embeddings, était déjà chargée par un autre chargeur de classes Java.
- **Raison de l’utilisation de l’IA** — L’erreur est apparue pendant les essais sur Payara que j’avais confiés à l’IA.
- **Prompt utilisé** — regle moi l erreur avec explication et a quoi faire.
- **Réponse de l’IA** — L’IA a arrêté le domaine Payara, l’a redémarré, puis a redéployé le WAR. Elle a ensuite vérifié le routage et la reformulation dans le chat.
- **Ce que j’ai appris** — Une compilation réussie ne garantit pas qu’un redéploiement à chaud fonctionnera. Dans ce cas, redémarrer Payara a permis de recharger la bibliothèque native.
