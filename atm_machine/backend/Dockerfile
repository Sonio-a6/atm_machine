# Use a lightweight Node.js Alpine environment
FROM node:22-alpine

# Install OpenJDK 17 so the server can spawn the Java VM
RUN apk add --no-cache openjdk17

# Define working directory inside image
WORKDIR /app

# Install standard dependencies
COPY package*.json ./
RUN npm install

# Copy all backend logic and server scripts
COPY . .

# Re-compile our AtmMachine reliably on the Linux cloud architecture
RUN javac AtmMachine.java

# Map the dynamically provided port
EXPOSE 3000

# Boot sequence command
CMD ["node", "server.js"]
