# Deployment Guide - Loan Management System

## Prerequisites
- GitHub repository with code
- Railway account (database)
- Render account (backend)
- Vercel account (frontend)

---

## Step 1: Deploy Backend on Render

### 1.1 Push Code to GitHub
```bash
git add .
git commit -m "Ready for deployment"
git push origin main
```

### 1.2 Create Render Web Service
1. Go to [render.com](https://render.com)
2. Click "New" → "Web Service"
3. Connect your GitHub repository
4. Select root directory: `./`
5. Build settings:
   - **Dockerfile path**: `./Dockerfile`
   - **Docker Context**: `./`
6. Click "Create Web Service"

### 1.3 Set Environment Variables
After service creation, add these environment variables:

| Variable | Value |
|----------|-------|
| `SPRING_DATASOURCE_URL` | `jdbc:mysql://root:lHhfXISCkQEdauRcxEkapAizVnAiAeCk@roundhouse.proxy.rlwy.net:58446/railway` |
| `SPRING_DATASOURCE_USERNAME` | `root` |
| `SPRING_DATASOURCE_PASSWORD` | `lHhfXISCkQEdauRcxEkapAizVnAiAeCk` |
| `JWT_SECRET` | Generate a secure random string (use: `openssl rand -base64 32`) |

### 1.4 Wait for Deployment
- Render will build the Docker image
- Deployment takes 5-10 minutes
- Monitor logs in Render dashboard

### 1.5 Get Backend URL
- Once deployed, copy your Render service URL
- Example: `https://lms-backend.onrender.com`
- Note: Append `/api` for API endpoints

---

## Step 2: Deploy Frontend on Vercel

### 2.1 Push Frontend Code
Ensure `frontend-repo` is pushed to GitHub (or use same repo with subdirectory)

### 2.2 Create Vercel Project
1. Go to [vercel.com](https://vercel.com)
2. Click "Add New" → "Project"
3. Import your GitHub repository
4. Configure:
   - **Framework Preset**: Vite
   - **Root Directory**: `frontend-repo` (if in same repo)
   - **Build Command**: `npm run build`
   - **Output Directory**: `dist`

### 2.3 Set Environment Variables
Add this environment variable in Vercel:

| Variable | Value |
|----------|-------|
| `VITE_API_URL` | Your Render backend URL with `/api` (e.g., `https://lms-backend.onrender.com/api`) |

### 2.4 Deploy
- Click "Deploy"
- Vercel will build and deploy in 1-2 minutes
- Copy your Vercel frontend URL

---

## Step 3: Post-Deployment Verification

### 3.1 Test Backend
```bash
# Test health endpoint
curl https://your-backend.onrender.com/

# Test API docs
# Open: https://your-backend.onrender.com/swagger-ui.html
```

### 3.2 Test Frontend
- Open your Vercel URL
- Try registering a new user
- Try logging in
- Navigate through role-based dashboards

### 3.3 Check CORS
- Ensure frontend can communicate with backend
- Check browser console for CORS errors

---

## Important Notes

### Database
- Your Railway MySQL database is already configured
- Connection string is in environment variables
- No additional database setup needed

### Security
- JWT_SECRET must be set in production
- Change Railway database password if exposed
- Enable SSL on Railway if not already

### Monitoring
- Render: Check logs in dashboard
- Vercel: Check deployments tab
- Railway: Monitor database connections

### Troubleshooting
- **Backend fails to start**: Check Render logs, verify environment variables
- **Frontend API errors**: Verify VITE_API_URL is correct
- **CORS errors**: Backend CORS is configured to allow all origins
- **Database connection**: Verify Railway database is running

---

## File Structure Summary

```
FullStack_Project/
├── Dockerfile              # Render deployment
├── render.yaml             # Render configuration
├── pom.xml                 # Maven build config
├── src/
│   └── main/
│       ├── java/           # Spring Boot backend
│       └── resources/
│           ├── application.properties      # Master config (prod profile)
│           ├── application-dev.properties  # Dev config
│           └── application-prod.properties # Production config
└── frontend-repo/
    ├── .env.example        # Environment variables template
    ├── package.json
    ├── vite.config.js      # Vite config with proxy
    └── vercel.json         # Vercel configuration
```

---

## URLs After Deployment

- **Backend**: `https://your-app.onrender.com`
- **Backend API**: `https://your-app.onrender.com/api`
- **Backend Docs**: `https://your-app.onrender.com/swagger-ui.html`
- **Frontend**: `https://your-app.vercel.app`
