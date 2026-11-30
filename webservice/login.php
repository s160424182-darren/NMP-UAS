<?php
require_once "db.php";

$email = isset($_POST["email"]) ? trim($_POST["email"]) : "";
$password = isset($_POST["password"]) ? trim($_POST["password"]) : "";

if ($email === "" || $password === "") {
    echo json_encode(array(
        "result" => "ERROR",
        "message" => "Email dan password wajib diisi"
    ));
    die();
}

try {
    $sql = "SELECT id, fullname, email, password, phone FROM users WHERE email = ? LIMIT 1";
    $stmt = $c->prepare($sql);
    $stmt->bind_param("s", $email);
    $stmt->execute();
    $result = $stmt->get_result();

    if ($result->num_rows === 0) {
        echo json_encode(array(
            "result" => "ERROR",
            "message" => "Email tidak ditemukan"
        ));
        die();
    }

    $user = $result->fetch_assoc();

    if (!password_verify($password, $user["password"])) {
        echo json_encode(array(
            "result" => "ERROR",
            "message" => "Password salah"
        ));
        die();
    }

    echo json_encode(array(
        "result" => "SUCCESS",
        "data" => array(
            "id" => (int) $user["id"],
            "fullname" => $user["fullname"],
            "email" => $user["email"],
            "phone" => $user["phone"]
        )
    ));
} catch (Exception $e) {
    echo json_encode(array(
        "result" => "ERROR",
        "message" => $e->getMessage()
    ));
}
?>