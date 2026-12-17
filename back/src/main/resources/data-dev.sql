-- Test data, loaded with the "dev" profile only.
-- Password of the three accounts: Motdepasse1!
INSERT IGNORE INTO users (user_id, username, email, password) VALUES
(1, 'alice', 'alice@example.com', '$2a$10$oQSQ4LMmypm3wtZxtgnf..bHsW0jbfO6/ugGF66xaTVVk1LjdO0xy'),
(2, 'bob', 'bob@example.com', '$2a$10$oQSQ4LMmypm3wtZxtgnf..bHsW0jbfO6/ugGF66xaTVVk1LjdO0xy'),
(3, 'chloe', 'chloe@example.com', '$2a$10$oQSQ4LMmypm3wtZxtgnf..bHsW0jbfO6/ugGF66xaTVVk1LjdO0xy');

-- First start only (no post yet): otherwise a restart would bring back a subscription the user has removed.
-- chloe has none, to see an empty feed.
INSERT INTO subscriptions (user_id, topic_id)
SELECT s.user_id, s.topic_id
FROM (SELECT 1 AS user_id, 1 AS topic_id
      UNION ALL SELECT 1, 5
      UNION ALL SELECT 1, 7
      UNION ALL SELECT 2, 1
      UNION ALL SELECT 2, 6) AS s
WHERE NOT EXISTS (SELECT 1 FROM posts);

-- Dates are in UTC.
INSERT IGNORE INTO posts (post_id, topic_id, author_id, title, content, created_at) VALUES
(1, 1, 2, 'Découvrir les records Java', 'Un record est une classe dont les champs ne changent plus une fois l''objet créé. Une ligne suffit, et le compilateur écrit le constructeur, les accesseurs, equals et hashCode.

Je m''en sers pour les objets échangés avec le front-end. Pour une entité JPA, par contre, ça ne marche pas : Hibernate a besoin d''un constructeur vide et de champs modifiables.', '2026-11-24 09:30:00'),
(2, 5, 1, 'Premiers pas avec les Signals', 'Un Signal garde une valeur et prévient l''écran quand elle change. On le crée avec signal(), on le lit en l''appelant comme une fonction et on le modifie avec set() ou update().

Ce qui me sert le plus, c''est computed() : la valeur se recalcule toute seule dès qu''un des Signals qu''elle lit change.', '2026-11-28 14:05:00'),
(3, 7, 3, 'Retrouver une requête lente avec EXPLAIN', 'La page mettait quatre secondes à s''afficher. J''ai mis EXPLAIN devant la requête, et MySQL a montré qu''il lisait toute la table pour trouver vingt lignes.

Un index sur la colonne du WHERE a suffi. Avant d''ajouter un cache, regardez ce que fait la base.', '2026-12-02 08:15:00'),
(4, 6, 2, 'Tester un endpoint avec MockMvc', 'MockMvc envoie une requête à l''API sans démarrer de serveur. On vérifie ensuite le code HTTP et le JSON renvoyé.

Je teste d''abord le cas normal, puis les refus : champ manquant, identifiant inconnu, utilisateur non connecté.', '2026-12-05 16:40:00'),
(5, 2, 1, 'Le await oublié', 'Un await oublié ne provoque pas d''erreur tout de suite. La fonction continue avec une promesse à la place du résultat, et ça casse plus loin, avec un message qui n''a rien à voir.

Quand l''écran affiche [object Promise], cherchez le await qui manque.', '2026-12-09 11:20:00'),
(6, 8, 3, 'Mon premier workflow GitHub Actions', 'J''ai commencé petit : à chaque push, GitHub installe le projet et lance les tests. Le fichier fait vingt lignes.

Il a servi dès la première semaine. Un test passait sur mon PC et échouait sur GitHub, à cause d''une majuscule dans un nom de fichier.', '2026-12-13 18:55:00');

INSERT IGNORE INTO comments (comment_id, post_id, author_id, content, created_at) VALUES
(1, 1, 1, 'Merci, je ne savais pas pour les entités JPA.', '2026-11-24 10:05:00'),
(2, 1, 2, 'Avec plaisir. Le message d''erreur de Hibernate n''aide pas beaucoup la première fois.', '2026-11-24 10:20:00'),
(3, 2, 3, 'Tu gardes RxJS pour les appels HTTP ?', '2026-11-29 07:45:00'),
(4, 2, 1, 'Oui, et je convertis le résultat en Signal avec toSignal().', '2026-11-29 08:10:00'),
(5, 3, 2, 'Même chose chez nous, sur une colonne de date.', '2026-12-02 09:00:00');
