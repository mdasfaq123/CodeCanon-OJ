<?php
require 'config.php';
if ($_SERVER['REQUEST_METHOD'] !== 'POST') json_out(['success' => false, 'message' => 'POST only'], 405);

$email = strtolower(input('email'));
$pass  = input('password');

$stmt = db()->prepare('SELECT id, full_name, email, password_hash FROM students WHERE email = ?');
$stmt->execute([$email]);
$user = $stmt->fetch();

if (!$user || !password_verify($pass, $user['password_hash'])) {
    json_out(['success' => false, 'message' => 'Invalid email or password'], 401);
}

json_out([
    'success'    => true,
    'student_id' => (int)$user['id'],
    'full_name'  => $user['full_name'],
    'email'      => $user['email'],
]);
