<?php
require_once "db.php";

$id = 0;
if (isset($_POST["id"])) 
    {
    $id = (int) $_POST["id"];
} 
else if (isset($_GET["id"])) 
    {
    $id = (int) $_GET["id"];
}

if ($id <= 0) 
    {
    echo json_encode(array("result" => "ERROR","message" => "ID user tidak valid"));
    die();
}

try 
{
    $sql = "SELECT id, fullname, email, phone FROM users WHERE id = ? LIMIT 1";
    $stmt = $c->prepare($sql);
    $stmt->bind_param("i", $id);
    $stmt->execute();
    $res = $stmt->get_result();

    if ($res->num_rows === 0) 
        {
        echo json_encode(array("result" => "ERROR","message" => "User tidak ditemukan"));
        die();
    }

    $user = $res->fetch_assoc();
    $user["id"] = (int) $user["id"];

   
    $sqlClaims = "SELECT c.id, o.title, o.merchant_name, o.price, c.claimed_at
                  FROM claims AS c
                  JOIN offers AS o ON c.offer_id = o.id
                  WHERE c.user_id = ?
                  ORDER BY c.claimed_at DESC";
    $stmt2 = $c->prepare($sqlClaims);
    $stmt2->bind_param("i", $id);
    $stmt2->execute();
    $resClaims = $stmt2->get_result();
    $claims = $resClaims->fetch_all(MYSQLI_ASSOC);

    $user["claims"] = $claims;

    echo json_encode(array("result" => "SUCCESS","data" => $user));
} 
catch (Exception $e) 
{
    echo json_encode(array("result" => "ERROR","message" => $e->getMessage()));
}
?>