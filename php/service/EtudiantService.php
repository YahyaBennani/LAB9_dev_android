<?php
include_once '../classes/Etudiant.php';
include_once '../connexion/Connexion.php';
include_once '../dao/IDao.php';

class EtudiantService implements IDao {
    private $connexion;

    public function __construct() {
        $this->connexion = (new Connexion())->getConnexion();
    }

    // Créer un étudiant (INSERT)
    public function create($o) {
        $query = "INSERT INTO Etudiant (nom, prenom, ville, sexe) VALUES (:nom, :prenom, :ville, :sexe)";
        $stmt = $this->connexion->prepare($query);
        $stmt->execute([
            ':nom'    => $o->getNom(),
            ':prenom' => $o->getPrenom(),
            ':ville'  => $o->getVille(),
            ':sexe'   => $o->getSexe()
        ]);
        // Récupérer l'id généré
        $o->setId($this->connexion->lastInsertId());
    }

    // Supprimer un étudiant (DELETE)
    public function delete($o) {
        $query = "DELETE FROM Etudiant WHERE id = :id";
        $stmt = $this->connexion->prepare($query);
        $stmt->execute([':id' => $o->getId()]);
    }

    // Mettre à jour un étudiant (UPDATE)
    public function update($o) {
        $query = "UPDATE Etudiant SET nom = :nom, prenom = :prenom, ville = :ville, sexe = :sexe WHERE id = :id";
        $stmt = $this->connexion->prepare($query);
        $stmt->execute([
            ':id'     => $o->getId(),
            ':nom'    => $o->getNom(),
            ':prenom' => $o->getPrenom(),
            ':ville'  => $o->getVille(),
            ':sexe'   => $o->getSexe()
        ]);
    }

    // Retourne tous les étudiants sous forme d'objets Etudiant
    public function findAll() {
        $query = "SELECT * FROM Etudiant";
        $stmt = $this->connexion->query($query);
        $rows = $stmt->fetchAll(PDO::FETCH_ASSOC);
        $etudiants = [];
        foreach ($rows as $row) {
            $etudiant = new Etudiant($row['nom'], $row['prenom'], $row['ville'], $row['sexe'], $row['id']);
            $etudiants[] = $etudiant;
        }
        return $etudiants;
    }

    // Retourne un étudiant par son id (objet Etudiant ou null)
    public function findById($id) {
        $query = "SELECT * FROM Etudiant WHERE id = :id";
        $stmt = $this->connexion->prepare($query);
        $stmt->execute([':id' => $id]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if ($row) {
            return new Etudiant($row['nom'], $row['prenom'], $row['ville'], $row['sexe'], $row['id']);
        }
        return null;
    }

    // Version pour les WS : retourne un tableau associatif JSON-friendly
    public function findAllApi() {
        $query = "SELECT * FROM Etudiant";
        $stmt = $this->connexion->query($query);
        return $stmt->fetchAll(PDO::FETCH_ASSOC);
    }
}
?>