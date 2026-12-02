<?php
require_once "db.php";

$id = isset($_POST["id"]) ? (int) $_POST["id"] : 0;
$fullname = isset($_POST["fullname"]) ? trim($_POST["fullname"]) : "";
$phone = isset($_POST["phone"]) ? trim($_POST["phone"]) : "";

if ($id <= 0 || $fullname === "" || $phone === "") {
    echo json_encode(array(
        "result" => "ERROR",
        "message" => "Nama lengkap dan nomor HP wajib diisi"
    ));
    die();
}

try {
    $sql = "UPDATE users SET fullname = ?, phone = ? WHERE id = ?";
    $stmt = $c->prepare($sql);
    $stmt->bind_param("ssi", $fullname, $phone, $id);
    $stmt->execute();

    echo json_encode(array(
        "result" => "SUCCESS",
        "message" => "Profil berhasil diperbarui"
    ));
} catch (Exception $e) {
    echo json_encode(array(
        "result" => "ERROR",
        "message" => $e->getMessage()
    ));
}
?>