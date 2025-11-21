-- Сделать пользователя goshan администратором

UPDATE users 
SET role = 'ADMIN' 
WHERE username = 'goshan';

-- Проверить
SELECT username, email, role FROM users WHERE username = 'goshan';
