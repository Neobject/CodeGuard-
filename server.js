const express = require('express');
const multer = require('multer');
const { exec } = require('child_process');
const path = require('path');
const fs = require('fs');

const app = express();
const PORT = 3000;

// Налаштування для збереження завантажених файлів у папку uploads
const upload = multer({ dest: 'uploads/' });

// Віддаємо статичні файли (наш майбутній веб-інтерфейс) з папки public
app.use(express.static(path.join(__dirname, 'public')));
app.use(express.json());

// Масив для зберігання логів (Замість БД PostgreSQL, щоб у тебе зараз все гарантовано запустилося без налаштування БД. Потім легко замінимо на реальний SQL)
let activityLogs = [];

// Ендпоінт 1: Сканування файлу
app.post('/api/scan', upload.single('codeFile'), (req, res) => {
    if (!req.file) {
        return res.status(400).json({ error: 'Будь ласка, завантажте файл з кодом.' });
    }

    const filePath = req.file.path;

    // Логуємо дію
    activityLogs.push({ action: 'scan_executed', time: new Date().toISOString() });

    // Шлях до скомпільованого C# сканера (переконайся, що він скомпільований командою dotnet build)
    // Зміни цей шлях, якщо твоя DLL лежить трохи інакше
    const scannerPath = path.join(__dirname, '..', 'scanner-engine', 'bin', 'Debug', 'net9.0', 'scanner-engine.dll'); 
    
    // Якщо ти запускаєш не через dll, а через "dotnet run", використаємо таку команду:
    const command = `dotnet run --project "${path.join(__dirname, '..', 'scanner-engine')}" "${filePath}"`;

    exec(command, (error, stdout, stderr) => {
        // Видаляємо тимчасовий файл після сканування
        fs.unlinkSync(filePath);

        if (error) {
            console.error(`Помилка запуску сканера: ${error}`);
            return res.status(500).json({ error: 'Помилка виконання сканера' });
        }

        try {
            // Парсимо JSON, який нам виплюнув C#
            const result = JSON.parse(stdout);
            res.json(result);
        } catch (parseError) {
            console.error('Помилка парсингу JSON від сканера:', stdout);
            res.status(500).json({ error: 'Некоректна відповідь від сканера' });
        }
    });
});

// Ендпоінт 2: Отримання статистики для графіка Chart.js
app.get('/api/stats', (req, res) => {
    // Рахуємо кількість запусків сканування
    const scanCount = activityLogs.filter(log => log.action === 'scan_executed').length;
    
    // Логуємо перегляд статистики
    activityLogs.push({ action: 'view_stats', time: new Date().toISOString() });
    const viewCount = activityLogs.filter(log => log.action === 'view_stats').length;

    res.json([
        { action: 'Запуски сканера', count: scanCount },
        { action: 'Перегляди статистики', count: viewCount }
    ]);
});

app.listen(PORT, () => {
    console.log(`CodeGuard сервер запущено на http://localhost:${PORT}`);
});