package com.tylercys;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.annotations.SerializedName;
import java.io.Reader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {

        // Read only the fields needed to construct login attempts.
        if (args.length != 1) {
            System.err.println("Usage: java -jar log-analyzer.jar <log_file.json>");
            return;
        }
        Path logFile = Path.of(args[0]);
        Gson gson = new GsonBuilder().setStrictness(com.google.gson.Strictness.STRICT).create();
        try (Reader reader = Files.newBufferedReader(logFile)) {
            LogEntry[] entries = gson.fromJson(reader, LogEntry[].class);
            if (entries == null) {
                throw new JsonParseException("Expected an array of login attempts");
            }
            ArrayList<LoginAttempt> loginAttempts = new ArrayList<>(entries.length);
            for (LogEntry entry : entries) {
                if (entry != null && entry.result != null) {
                entry.result = entry.result.strip().toUpperCase();
            }
                if (entry == null || entry.timestamp == null || entry.account == null
                        || entry.source == null || !("SUCCESS".equals(entry.result)
                        || "FAILURE".equals(entry.result))) {
                    throw new JsonParseException("Invalid login entry: timestamp, account, source, and a SUCCESS/FAILURE result are required");
                }
                loginAttempts.add(new LoginAttempt(entry.timestamp, entry.account, entry.source, entry.result));
            }
            new LogAnalyzerCli().run(loginAttempts);
        }
        catch (IOException e) {
            System.err.println("Error reading log file: " + e.getMessage());
        }
        catch (JsonParseException e) {
            System.err.println("Invalid log format. Expected a JSON array like this:");
            System.err.println(
                """
                [
                {
                    "timestamp": "2026-11-10T02:10:00Z",
                    "account": "admin",
                    "source": "192.0.2.50",
                    "result": "FAILURE"
                }
                ]
                """);
            System.err.println("Result must be SUCCESS or FAILURE.");
        }
    }

    private static class LogEntry {
        @SerializedName(value = "timestamp", alternate = {
            "@timestamp", "time", "datetime", "dateTime",
            "event_time", "eventTime", "event_timestamp", "eventTimestamp",
            "login_time", "loginTime", "date"
        })
        String timestamp;

        @SerializedName(value = "account", alternate = {
            "user", "username", "user_name", "userName",
            "account_name", "accountName", "login_name", "loginName",
            "target_user", "targetUser", "TargetUserName", "principal"
        })
        String account;

        @SerializedName(value = "source", alternate = {
            "ip", "ip_address", "ipAddress",
            "src_ip", "srcIp", "source_ip", "sourceIp",
            "client_ip", "clientIp", "remote_ip", "remoteIp",
            "remote_addr", "remoteAddr", "IpAddress"
        })
        String source;

        @SerializedName(value = "result", alternate = {
            "status", "outcome", "login_result", "loginResult",
            "login_status", "loginStatus", "auth_result", "authResult",
            "auth_status", "authStatus", "event_outcome", "eventOutcome"
        })
        String result;
    }
}
