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
    echo json_encode(array(
        "result" => "ERROR",
        "message" => "ID offer tidak valid"
    ));
    die();
}

try 
{
    $sql = "SELECT * FROM offers WHERE id = ? LIMIT 1";
    $stmt = $c->prepare($sql);
    $stmt->bind_param("i", $id);
    $stmt->execute();
    $result = $stmt->get_result();

    if ($result->num_rows === 0) 
        {
        echo json_encode(array(
            "result" => "ERROR",
            "message" => "Data paket tidak ditemukan"
        ));
        die();
    }

    $row = $result->fetch_assoc();

    
    $sqlItems = "SELECT item_name, qty FROM offer_items WHERE offer_id = ?";
    $stmt2 = $c->prepare($sqlItems);
    $stmt2->bind_param("i", $id);
    $stmt2->execute();
    $resultItems = $stmt2->get_result();
    $items = array();
    while ($item = $resultItems->fetch_assoc()) {
        $items[] = array(
            "item_name" => $item["item_name"],
            "qty" => (string) $item["qty"]
        );
    }

    $row["id"] = (int) $row["id"];
    $row["is_halal"] = (bool) $row["is_halal"];
    $row["is_available"] = (bool) $row["is_available"];
    $row["price"] = (int) $row["price"];
    $row["num_likes"] = (int) $row["num_likes"];
    $row["items"] = $items;

    echo json_encode(array(
        "result" => "SUCCESS",
        "data" => $row
    ));
} 
catch (Exception $e) 
{
    echo json_encode(array(
        "result" => "ERROR",
        "message" => $e->getMessage()
    ));
}
?>