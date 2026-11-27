
# Java Multi-Client TCP Chat System

## Description
A multi-client TCP chat application developed
using Java Socket Programming.

## Technologies
- Java
- TCP/IP
- ServerSocket
- ExecutorService
- Fixed Thread Pool
- ConcurrentHashMap
- Multithreading
- Java Swing

## Features
- Multiple client connections
- Unique usernames
- JOIN command
- MSG command
- USERS command
- QUIT command
- Message broadcasting
- Thread-safe client management
- Graphical user interface

## Port
5000

## How to Run

Compile:
javac ChatServer.java ChatClient.java ChatClientGUI.java

Start Server:
java ChatServer

Start Console Client:
java ChatClient

Start GUI Client:
java ChatClientGUI

## Screenshots
See the Screenshots folder.

## Architecture
The server accepts connections using ServerSocket.
A fixed thread pool manages client tasks.
ConcurrentHashMap stores connected clients.
Messages are broadcast to connected users.
