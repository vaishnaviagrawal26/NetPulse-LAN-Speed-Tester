# NetPulse – LAN Network Speed Tester

NetPulse is a Java-based desktop application that is used to test network transfer speed between two computers connected over a LAN.

The application uses socket programming to transfer data between a server and a client and calculates the time taken and transfer speed.

## Features

- Upload and download speed testing
- Different data sizes: 1 MB, 5 MB, 10 MB and 25 MB
- Server and client connection using TCP sockets
- Displays transfer time and speed in Mbps
- Graph to view test results
- Saves previous test results in history
- Export test history to CSV
- Simple graphical interface using Java Swing

## Technologies Used

- Java
- Java Swing
- TCP Socket Programming
- NetBeans IDE

## How to Run

1. Download or clone this repository.
2. Open the project in NetBeans.
3. Build the project.
4. Run the `Main.java` file.

## How to Use

1. Open NetPulse.
2. Start the server on one computer.
3. Open the client on another computer connected to the same LAN.
4. Enter the server computer's IP address in the client.
5. Select the data size.
6. Click Upload or Download to start the test.
7. View the speed and transfer results.

For testing on a single computer, you can use `127.0.0.1` as the server IP address.
