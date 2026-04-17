<?php
if ($_SERVER["REQUEST_METHOD"] == "POST") {
    include_once '../service/EtudiantService.php';
    $id = $_POST['id'] ?? 0;

    if ($id) {
        $es = new EtudiantService();
        $etudiant = $es->findById($id);
        if ($etudiant) {
            $es->delete($etudiant);
            header('Content-Type: application/json');
            echo json_encode(['success' => true]);
        } else {
            http_response_code(404);
            echo json_encode(['error' => 'Étudiant non trouvé']);
        }
    } else {
        http_response_code(400);
        echo json_encode(['error' => 'ID manquant']);
    }
}
?>