# Security Log Analyzer

A Java command-line tool for reviewing authentication logs. It reads a JSON file and provides tools to filter the login attempts.

## Getting started

Install JDK 25 and Maven. From the project folder, run the following command in PowerShell to compile the project and analyze the included `log.json` sample.

```powershell
mvn compile exec:java '-Dexec.mainClass=com.tylercys.Main' '-Dexec.args=log.json'
```

For a quick test, choose **2** and press Enter at the account prompt. The sample contains 70 login attempts, including 45 failures.

To analyze your own log, pass its file path as the program’s single argument.

## JSON log format

The file must contain a JSON array with one object per login attempt.

```json
[
  {
    "timestamp": "2026-11-10T02:10:00Z",
    "account": "admin",
    "source": "192.0.2.50",
    "result": "FAILURE"
  }
]
```

| Field | Expected value | Example aliases |
| --- | --- | --- |
| `timestamp` | UTC date and time, as shown above | `@timestamp`, `time`, `event_time` |
| `account` | Account name | `user`, `username`, `accountName` |
| `source` | Source IP address | `ip`, `src_ip`, `client_ip` |
| `result` | `SUCCESS` or `FAILURE` | `status`, `outcome`, `auth_result` |

Extra fields are ignored.

## Repeated-failure checks

Select **5** and enter an account name, or press Enter to check each account. Then enter the minimum number of failures and the time window in minutes.

Use chronologically sorted entries from a single UTC day for this check.