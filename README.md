Introduction
This project implements access control functionality for a digital twin system based on Fabric.

Code Structure
- Server side: The server is written using Spring Boot, with fabric-sdk connecting to the Fabric network to invoke chaincode.
- Device side: Invokes the interface services provided by the server, which can be tested using Postman.
- Chaincode: Implements specific functions (such as write operations) for invocation by the server.

Installation Steps
1. Install Fabric's test-network according to the Fabric network configuration tutorial.
2. Deploy the written chaincode to the network.
3. Modify the server side according to the configured network information (peer, order port numbers) and the names of the network and chaincode.
4. Invoke the functions according to the function names and parameters of the written chaincode.
5. Package the server into a JAR file and test the running time.

Configuration Environment
- JDK 1.8
- Maven-3.8.6
- Fabric 2.2

Gudide of installing Fabric-test-network: https://www.bilibili.com/video/BV1eS4y1L7Zo?spm_id_from=333.788.videopod.sections&vd_source=2bbe5417278fb03b0b10194888806e79