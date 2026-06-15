using System;
using System.IO;
using System.Text.Json;
using System.Text.RegularExpressions;
using System.Collections.Generic;

namespace CodeGuardScanner
{
    class Program
    {
        static void Main(string[] args)
        {
            if (args.Length == 0 || !File.Exists(args[0]))
            {
                var errorResult = new { status = "error", message = "Файл не знайдено або шлях не вказано." };
                Console.WriteLine(JsonSerializer.Serialize(errorResult));
                return;
            }

            string filePath = args[0];
            string code = File.ReadAllText(filePath);
            var vulnerabilities = new List<object>();

            if (Regex.IsMatch(code, @"SELECT\s+.*\s+FROM\s+.*WHERE.*=\s*'.*'", RegexOptions.IgnoreCase))
            {
                vulnerabilities.Add(new { type = "SQL Injection (SQLi)", severity = "HIGH", description = "Знайдено пряме підставлення рядків у SQL-запит. Використовуйте параметризовані запити." });
            }

            if (Regex.IsMatch(code, @"innerHTML\s*=\s*.*(request|query|params)", RegexOptions.IgnoreCase) || Regex.IsMatch(code, @"<script>.*</script>", RegexOptions.IgnoreCase))
            {
                vulnerabilities.Add(new { type = "Cross-Site Scripting (XSS)", severity = "MEDIUM", description = "Знайдено потенційно небезпечне вставлення даних в HTML. Дані потрібно санітизувати." });
            }

            if (Regex.IsMatch(code, @"password\s*=\s*['""][^'""]+['""]", RegexOptions.IgnoreCase))
            {
                vulnerabilities.Add(new { type = "Hardcoded Secrets", severity = "HIGH", description = "Паролі або ключі доступу вшиті прямо в код. Використовуйте змінні середовища (.env)." });
            }

            var finalResult = new { status = "success", file = Path.GetFileName(filePath), vulnerabilitiesFound = vulnerabilities.Count, vulnerabilities = vulnerabilities };
            Console.WriteLine(JsonSerializer.Serialize(finalResult));
        }
    }
}