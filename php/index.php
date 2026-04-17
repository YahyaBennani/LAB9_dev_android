<?php
header('Content-Type: text/html; charset=utf-8');
?>
<!DOCTYPE html>
<html>
<head>
    <title>Gestion des étudiants - API</title>
</head>
<body>
    <h1>API Étudiants</h1>
    <ul>
        <li><a href="ws/loadEtudiant.php">Voir tous les étudiants (GET)</a></li>
        <li>Ajouter un étudiant (POST) → <code>ws/createEtudiant.php</code></li>
    </ul>
</body>
</html>