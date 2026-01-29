# Ditto Connection Troubleshooting Guide

## Error: HTTP/1.1 502 Bad Gateway

This error means your application cannot reach the Ditto server at the configured WebSocket endpoint.

## Common Causes & Solutions

### 1. **Ditto Server Not Running**
   - **Check**: Is the Ditto server running?
   - **Solution**: Start your Ditto server instance
   - **Verify**: Check if Ditto is accessible via HTTP first:
     ```bash
     curl http://localhost:8081/api/2/status
     ```
     or open in browser: `http://localhost:8081/api/2/status`

### 2. **Wrong Port Number**
   - **Check**: Your configuration uses `ws://localhost:8081/ws/2`
   - **Solution**: Verify your Ditto server is running on port 8081
   - **Common Ditto ports**:
     - Default HTTP port: `8080`
     - Default WebSocket port: `8080` (same as HTTP)
     - If using Docker: Check port mappings

### 3. **Incorrect WebSocket Endpoint Path**
   - **Current**: `ws://localhost:8081/ws/2`
   - **Common Ditto WebSocket endpoints**:
     - `ws://localhost:8080/ws/2` (if Ditto runs on port 8080)
     - `ws://localhost:8081/ws/2` (if Ditto runs on port 8081)
     - `ws://localhost:8080/api/2/ws` (alternative path)
   - **Solution**: Check your Ditto server documentation or configuration

### 4. **Ditto Running Behind Proxy/Gateway**
   - **Check**: Is Ditto behind a reverse proxy or gateway?
   - **Solution**: 
     - If behind nginx/traefik, ensure WebSocket upgrade is configured
     - Check proxy headers and WebSocket support
     - Try connecting directly to Ditto (bypass proxy)

### 5. **Docker/Container Network Issues**
   - **Check**: If Ditto runs in Docker, is it accessible from your app?
   - **Solution**:
     - If app is outside Docker: Use `localhost` or `127.0.0.1`
     - If app is in Docker: Use Docker service name or `host.docker.internal`
     - Check Docker port mappings: `docker ps` and verify ports

### 6. **Firewall/Network Restrictions**
   - **Check**: Is port 8081 blocked?
   - **Solution**: 
     - Check firewall rules
     - Verify network connectivity: `telnet localhost 8081` or `nc -zv localhost 8081`

## Quick Diagnostic Steps

### Step 1: Verify Ditto Server is Running
```bash
# Check if Ditto HTTP API is accessible
curl http://localhost:8081/api/2/status

# Or check if port is listening
netstat -an | grep 8081
# On Windows:
netstat -an | findstr 8081
```

### Step 2: Test WebSocket Connection Manually
You can use a WebSocket client tool or browser console:
```javascript
// In browser console (if Ditto is accessible)
const ws = new WebSocket('ws://localhost:8081/ws/2');
ws.onopen = () => console.log('Connected!');
ws.onerror = (e) => console.error('Error:', e);
```

### Step 3: Check Your Configuration
Verify `application.yml`:
```yaml
ditto:
  websocket-uri: "ws://localhost:8081/ws/2"  # Check this matches your Ditto setup
  username: "ditto"                           # Verify credentials
  password: "ditto"                           # Verify credentials
```

### Step 4: Check Ditto Server Logs
Look at your Ditto server logs for:
- Connection attempts
- Authentication failures
- WebSocket upgrade errors

## Common Ditto Setup Scenarios

### Scenario 1: Local Ditto (Docker)
```yaml
ditto:
  websocket-uri: "ws://localhost:8080/ws/2"  # Usually port 8080
```

### Scenario 2: Ditto Sandbox/Cloud
```yaml
ditto:
  websocket-uri: "wss://ditto.eclipse.org/ws/2"  # Note: wss:// for HTTPS
```

### Scenario 3: Ditto Behind Reverse Proxy
```yaml
ditto:
  websocket-uri: "ws://your-domain.com/ws/2"
  # Ensure proxy supports WebSocket upgrade
```

## Testing Connection Without Starting App

You can temporarily modify the configuration to allow the app to start even if Ditto is unavailable:

```yaml
ditto:
  fail-on-startup: false  # App will start but Ditto operations will fail
```

However, note that the current implementation requires a connected client, so this won't work. You would need to modify the code to handle disconnected state.

## Next Steps

1. **Verify Ditto server is running** - Check the most common issue first
2. **Check port and endpoint** - Ensure they match your Ditto configuration
3. **Test HTTP API first** - If HTTP works but WebSocket doesn't, it's a WebSocket-specific issue
4. **Check Ditto logs** - Look for connection attempts and errors
5. **Verify credentials** - Ensure username/password are correct

## Getting Help

If none of the above works:
1. Check Ditto server logs
2. Verify Ditto version compatibility (you're using ditto-client 3.0.0)
3. Check Ditto documentation for WebSocket endpoint configuration
4. Verify network connectivity and firewall rules

