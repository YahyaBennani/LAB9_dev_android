<?php
if ($_SERVER["REQUEST_METHOD"] == "POST") {
    include_once '../service/EtudiantService.php';
    $id = $_POST['id'] ?? 0;
    $nom = $_POST['nom'] ?? '';
    $prenom = $_POST['prenom'] ?? '';
    $ville = $_POST['ville'] ?? '';
    $sexe = $_POST['sexe'] ?? '';

    if ($id && $nom && $prenom && $ville && $sexe) {
        $es = new EtudiantService();
        $etudiant = new Etudiant($nom, $prenom, $ville, $sexe, $id);
        $es->update($etudiant);
        header('Content-Type: application/json');
        echo json_encode(['success' => true]);
    } else {
        http_response_code(400);
        echo json_encode(['error' => 'Données incomplètes']);
    }
}
?>