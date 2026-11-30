### COMPILE ###

# Compile Client
javac -d bin -sourcepath src\client `
src\client\Main.java `
src\client\controller\ChatController.java `
src\client\model\Message.java `
src\client\model\User.java `
src\client\network\Client.java `
src\client\view\Chat.java `
src\client\view\Login.java

# Compile Server
javac -d bin -sourcepath src `
  src\server\Server.java `
  src\server\SocketSpawner.java `
  src\server\UserManager.java

# Compile Common
javac -d bin\common

### RUN ###

# Run client
java -cp bin\client Main

# Run server
java -cp bin\server server.Server

