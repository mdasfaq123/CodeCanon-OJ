<?php
require 'config.php';
if ($_SERVER['REQUEST_METHOD'] !== 'POST') json_out(['success' => false, 'message' => 'POST only'], 405);

$name  = input('full_name');
$email = strtolower(input('email'));
$pass  = input('password');
$phone = input('phone');
$type  = input('institution_type');
$inst  = input('institution_name');
$class = input('class_level');

if (!$name || !filter_var($email, FILTER_VALIDATE_EMAIL) || strlen($pass) < 6
    || !in_array($type, ['school', 'college'], true) || !$inst || !$class) {
    json_out(['success' => false, 'message' => 'Invalid or missing fields'], 400);
}

$stmt = db()->prepare('SELECT id FROM students WHERE email = ?');
$stmt->execute([$email]);
if ($stmt->fetch()) json_out(['success' => false, 'message' => 'Email already registered'], 409);

$hash = password_hash($pass, PASSWORD_DEFAULT);
db()->prepare('INSERT INTO students (full_name, email, password_hash, phone, institution_type, institution_name, class_level)
               VALUES (?, ?, ?, ?, ?, ?, ?)')
    ->execute([$name, $email, $hash, $phone, $type, $inst, $class]);

json_out(['success' => true, 'message' => 'Account created. Please log in.']);
