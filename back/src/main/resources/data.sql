-- The MVP has no admin area, so the topics are inserted at startup.
-- INSERT IGNORE: a row that is already there is left untouched.
INSERT IGNORE INTO topics (topic_id, name, description) VALUES
(1, 'Java', 'Le langage, la JVM et ses bibliothèques. Nouveautés des dernières versions, astuces et retours d''expérience.'),
(2, 'JavaScript', 'Le langage du web, dans le navigateur comme sur un serveur avec Node.js.'),
(3, 'Python', 'Scripts, API, analyse de données et automatisation.'),
(4, 'Web3', 'Blockchain, contrats intelligents et applications décentralisées.'),
(5, 'Angular', 'Composants, Signals, RxJS et formulaires : tout ce qui touche au framework.'),
(6, 'Spring', 'Spring Boot, Spring Data et Spring Security pour construire des API en Java.'),
(7, 'Bases de données', 'SQL, modélisation, index et requêtes trop lentes.'),
(8, 'DevOps', 'Intégration continue, conteneurs et mise en production.');
