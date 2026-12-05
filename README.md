### COMPILE ###

# Compile Client
javac -d bin -sourcepath src src\client\Main.java

# Compile Server
javac -d bin -sourcepath src `
  src\server\Server.java `
  src\server\ClientHandler.java `
  src\server\UserManager.java

### RUN ###

# Run client
java -cp bin client.Main

# Run server
java -cp bin server.Server
