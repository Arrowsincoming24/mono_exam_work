# 📦 Swagger/OpenAPI Export Guide

## How to Export Swagger Documentation for Offline Sharing

This guide shows you how to export the Swagger/OpenAPI documentation so you can share it with someone who **won't be running the application**.

---

## 🚀 Quick Export (Automated)

### Option 1: Use the Export Script
We've created a PowerShell script that exports everything for you:

```powershell
# Make sure the application is running first!
powershell -ExecutionPolicy Bypass -File export-swagger.ps1
```

This will create:
- ✅ `swagger-openapi.json` - OpenAPI specification in JSON format
- ✅ `swagger-ui.html` - Swagger UI HTML page (basic)

---

## 📥 Manual Export Methods

### Method 1: Download OpenAPI JSON Specification

**While the app is running**, download the OpenAPI spec:

```powershell
# Using PowerShell
Invoke-WebRequest -Uri 'http://localhost:8080/fd-simulator/v3/api-docs' -OutFile 'swagger-openapi.json'
```

Or simply open in browser and save:
```
http://localhost:8080/fd-simulator/v3/api-docs
```

**File:** `swagger-openapi.json` (28 KB)

---

### Method 2: Use Swagger UI Export Feature

1. Open Swagger UI in your browser:
   ```
   http://localhost:8080/fd-simulator/swagger-ui/index.html
   ```

2. Look for the **Download** button at the top of the page

3. Click it and select:
   - **JSON** - For OpenAPI JSON format
   - **YAML** - For OpenAPI YAML format (if available)

---

## 🎯 What to Share with Others

### For Developers/Technical Users

Share the **OpenAPI JSON file** (`swagger-openapi.json`):
- ✅ Can be imported into **Postman**
- ✅ Can be imported into **Insomnia**
- ✅ Can be used with **Swagger Editor** (https://editor.swagger.io)
- ✅ Can generate client SDKs using **OpenAPI Generator**
- ✅ Can be viewed in **VS Code** with OpenAPI extensions

### For Non-Technical Users

Create a **static Swagger UI** using online tools:

1. **Option A: Use Swagger Editor Online**
   - Go to https://editor.swagger.io
   - Click **File** → **Import File**
   - Upload your `swagger-openapi.json`
   - Share the URL or export as HTML

2. **Option B: Use Redoc**
   - Go to https://redocly.github.io/redoc/
   - Upload your `swagger-openapi.json`
   - Get a beautiful, interactive documentation page

3. **Option C: Generate Static HTML**
   - Use `redoc-cli` to generate standalone HTML:
   ```bash
   npx @redocly/cli build-docs swagger-openapi.json -o api-docs.html
   ```

---

## 📤 Sharing Options

### Option 1: Email/File Sharing
Simply send the `swagger-openapi.json` file via:
- Email attachment
- Slack/Teams
- Google Drive/OneDrive
- USB drive

### Option 2: Online Viewers
Upload to online OpenAPI viewers:
- **Swagger Editor**: https://editor.swagger.io
- **Swagger UI**: https://petstore.swagger.io (paste your JSON)
- **Redoc**: https://redocly.github.io/redoc/

### Option 3: Generate Documentation Website
Use tools to generate a static documentation site:

**Using Redoc CLI:**
```bash
npm install -g @redocly/cli
redocly build-docs swagger-openapi.json -o api-documentation.html
```

**Using Swagger UI Dist:**
```bash
# Download Swagger UI distribution
# Replace the default swagger.json with your swagger-openapi.json
# Host the folder on any web server
```

---

## 🛠️ Tools for Viewing OpenAPI Files

### Desktop Tools
1. **Postman** - Import as API collection
2. **Insomnia** - Import as workspace
3. **VS Code** - Use OpenAPI extensions
4. **Swagger Inspector** - Test APIs

### Online Tools
1. **Swagger Editor** - https://editor.swagger.io
2. **Swagger UI** - https://petstore.swagger.io
3. **Redoc** - https://redocly.github.io/redoc/
4. **Stoplight** - https://stoplight.io

### Browser Extensions
1. **OpenAPI Viewer** (Chrome/Edge)
2. **Swagger Viewer** (Firefox)

---

## 📋 What's Included in the Export

The `swagger-openapi.json` file contains:

✅ **All API Endpoints** - Complete list of all endpoints
✅ **Request/Response Schemas** - Data models and structures
✅ **Authentication Details** - JWT Bearer token requirements
✅ **Parameter Descriptions** - Query params, path params, body params
✅ **Response Codes** - HTTP status codes and meanings
✅ **Example Values** - Sample requests and responses
✅ **API Metadata** - Version, title, description

---

## 🎨 Creating Beautiful Documentation

### Using Redoc (Recommended)

Redoc creates beautiful, responsive API documentation:

```bash
# Install Redoc CLI
npm install -g @redocly/cli

# Generate standalone HTML
redocly build-docs swagger-openapi.json -o fd-simulator-api-docs.html

# The output file can be opened in any browser without a server!
```

**Result:** A single HTML file that can be:
- Opened directly in any browser
- Shared via email
- Hosted on any web server
- Embedded in documentation sites

---

## 📊 Import into Postman

1. Open Postman
2. Click **Import** button
3. Select **File** tab
4. Choose `swagger-openapi.json`
5. Click **Import**

✅ All endpoints will be imported as a collection
✅ Request bodies will be pre-filled with examples
✅ Authentication can be configured once for all requests

---

## 🔄 Keeping Documentation Updated

Every time you make changes to the API:

1. **Restart the application**
2. **Re-run the export script:**
   ```powershell
   powershell -ExecutionPolicy Bypass -File export-swagger.ps1
   ```
3. **Share the updated file**

---

## 💡 Pro Tips

### Tip 1: Version Your API Docs
```
swagger-openapi-v1.0.0.json
swagger-openapi-v1.1.0.json
```

### Tip 2: Add to Git Repository
```bash
git add swagger-openapi.json
git commit -m "Update API documentation"
```

### Tip 3: Automate Export in CI/CD
Add to your build pipeline:
```yaml
- name: Export OpenAPI Spec
  run: |
    mvn spring-boot:start
    sleep 10
    curl http://localhost:8080/fd-simulator/v3/api-docs > swagger-openapi.json
    mvn spring-boot:stop
```

### Tip 4: Host on GitHub Pages
1. Generate static HTML with Redoc
2. Push to `gh-pages` branch
3. Access at: `https://yourusername.github.io/your-repo/`

---

## 📞 Support

If someone receives your OpenAPI file and needs help:

1. **For viewing**: Direct them to https://editor.swagger.io
2. **For testing**: They'll need the actual API running or a deployed version
3. **For integration**: They can use the file to generate client code

---

## ✅ Checklist for Sharing

Before sharing the documentation:

- [ ] Application is running
- [ ] Exported `swagger-openapi.json` successfully
- [ ] Verified file size is reasonable (20-50 KB)
- [ ] Tested opening in Swagger Editor
- [ ] Included README with API base URL
- [ ] Documented authentication requirements
- [ ] Provided example credentials (if applicable)
- [ ] Noted any environment-specific configurations

---

## 🎯 Summary

**For Quick Sharing:**
```powershell
# 1. Start the app
mvn spring-boot:run

# 2. Export the spec (in another terminal)
powershell -ExecutionPolicy Bypass -File export-swagger.ps1

# 3. Share swagger-openapi.json file
```

**Recipients can:**
- View in Swagger Editor (https://editor.swagger.io)
- Import into Postman/Insomnia
- Generate client code
- Create beautiful docs with Redoc

---

**That's it! Your API documentation is now portable and shareable! 🚀**
