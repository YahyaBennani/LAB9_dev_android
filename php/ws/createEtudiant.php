<?php
// Accepte les paramètres aussi bien en GET (URL) qu'en POST (body)
include_once '../service/EtudiantService.php';

// Récupération des paramètres depuis GET ou POST
$nom = $_REQUEST['nom'] ?? '';
$prenom = $_REQUEST['prenom'] ?? '';
$ville = $_REQUEST['ville'] ?? '';
$sexe = $_REQUEST['sexe'] ?? '';

if ($nom && $prenom && $ville && $sexe) {
    $es = new EtudiantService();
    $etudiant = new Etudiant($nom, $prenom, $ville, $sexe);
    $es->create($etudiant);

    header('Content-Type: application/json');
    echo json_encode($es->findAllApi());
} else {
    http_response_code(400);
    echo json_encode(['error' => 'Tous les champs (nom, prenom, ville, sexe) sont requis']);
}
?>