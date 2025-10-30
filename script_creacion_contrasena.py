import json
import smtplib
import os
import random




SECRET_TOKEN = "mF8Xk9u2l7OaB5FZqvH2j1sW9cR8yTzP6aQvB0xE3fI"




def lambda_handler(event, context):
    # Verificar token en headers
    headers = event.get("headers") or {}
    token = headers.get("x-api-key")

    if not token or token != SECRET_TOKEN:
        return {
            "statusCode": 403,
            "body": json.dumps({"message": "Forbidden: Invalid token"})
        }

    # Leer datos del correo desde body
    try:
        body = json.loads(event.get("body") or "{}")
        email = body["email"]
    except Exception as e:
        return {
            "statusCode": 400,
            "body": json.dumps({"message": "Bad Request: Missing fields", "error": str(e)})
        }

    verification_code = random.randint(100000, 999999)
    return {
        "statusCode": 200,
        "body": json.dumps({"verification_code":verification_code })
    }
