<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>错误 - 大学图书管理系统</title>
    <style>
        body {
            font-family: 'Arial', 'Microsoft YaHei', sans-serif;
            background-color: #f4f4f4;
            color: #333;
            display: flex;
            justify-content: center;
            align-items: center;
            height: 100vh;
            margin: 0;
        }
        .container {
            text-align: center;
            background-color: #fff;
            padding: 40px;
            border-radius: 8px;
            box-shadow: 0 4px 8px rgba(0,0,0,0.1);
        }
        h1 {
            font-size: 3em;
            color: #d9534f;
            margin-bottom: 20px;
        }
        p {
            font-size: 1.2em;
            margin-bottom: 30px;
        }
        a {
            display: inline-block;
            padding: 10px 20px;
            background-color: #337ab7;
            color: #fff;
            text-decoration: none;
            border-radius: 5px;
            transition: background-color 0.3s;
        }
        a:hover {
            background-color: #286090;
        }
    </style>
</head>
<body>
    <div class="container">
        <h1>出错啦！</h1>
        <p>抱歉，您访问的页面似乎遇到了问题。</p>
        <p>
            <%
                String errorMessage = "未知错误";
                int statusCode = response.getStatus();
                if (statusCode != 0) {
                    errorMessage = "HTTP 错误码: " + statusCode;
                } else if (exception != null) {
                    errorMessage = exception.getMessage();
                }
            %>
            错误信息: <%= errorMessage %>
        </p>
        <a href="${pageContext.request.contextPath}/">返回首页</a>
    </div>
</body>
</html>
