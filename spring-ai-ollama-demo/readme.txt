◎ OLLAMA
(X) set OLLAMA_HOST=0.0.0.0:11434
set OLLAMA_HOST=:11434

echo %OLLAMA_HOST%

ollama pull gemma4:e2b

ollama run gemma4:e2b

ollama pull embeddinggemma:latest

◎ MariaDB
MariaDB [(none)]> create database ollama;
Query OK, 1 row affected (0.002 sec)

MariaDB [(none)]> create user 'ollama'@'%' identified by 'ollama';
Query OK, 0 rows affected (0.011 sec)

MariaDB [(none)]> grant all privileges on ollama.* to 'ollama'@'%';
Query OK, 0 rows affected (0.011 sec)

MariaDB [(none)]> show databases;
+--------------------+
| Database           |
+--------------------+
| demo               |
| edmc               |
| hddbscan           |
| hr                 |
| information_schema |
| mysql              |
| ollama             |
| performance_schema |
| sys                |
| timetabling        |
+--------------------+
10 rows in set (0.001 sec)


◎ exaone3.5
: thinking을 지원하지 않는다는 에러가 발생함
ollama pull exaone3.5:latest
set OLLAMA_HOST=:11434
ollama run exaone3.5:7.8b

