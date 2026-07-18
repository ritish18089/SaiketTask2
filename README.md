# GalleryEditor - 💫 Turn Moments into Masterpieces
A brief description of what this project does and who it's for.

## 🌟 Overview
Gallery Editor is a modern Android application developed using Java and Android Studio that enables users to organize, manage, and edit their photos and videos through a clean and intuitive interface. The application provides essential image editing tools such as crop, adjust, frame, and markup, along with gallery management, favorites, camera integration, and secure user authentication. Designed with Material Design 3, the app delivers a smooth and responsive user experience while ensuring efficient media management.

## 🚀 Features
### 🔐 Authentication
- User Registration
- Secure Login
- Logout
- Change Password
- Editable User Profile

### 🖼 Gallery Management
- Browse Photos & Videos
- View All Media
- Images Tab
- Videos Tab
- Albums
- Search Media
- Grid Layout

### 📷 Camera
- Capture Photos
- Camera Integration
- Instant Gallery Refresh

### 🎨 Image Editing
- Crop Images
- Adjust Brightness
- Adjust Contrast
- Shadows & Highlights
- Frames
- Markup Tools
- Export Edited Images

### ⭐ Favorites
- Add/Remove Favorites
- Favorite Images
- Favorite Videos
- Search Favorites

### 👤 Profile
- Profile Picture
- Username
- Email
- Edit Profile
- Theme Selection
- About App

### 🌙 Theme
- System Theme
- Light Theme
- Dark Theme

### ℹ About
- Privacy Policy
- Terms & Conditions

## 🛠 Technology Stack
### Frontend
- Java
- XML
- Material Design 3

### Backend
- Firebase Authentication
- Cloud Firestore

### Android Components
- RecyclerView
- GridLayoutManager
- CameraX
- MediaStore
- Glide

### Development Tools
- Android Studio
- Firebase Console
- Git & GitHub

## 📂 Architecture
The Gallery Editor application follows a layered architecture, where each layer is responsible for a specific task. This separation improves maintainability, scalability, and performance.
- **User:** The user interacts with the application through features such as Login, Gallery, Camera, Image Editor, Favorites, and Profile.
- **Android UI Layer:** This layer contains the Activities, RecyclerViews, and Material Design UI components that display data and handle user interactions.
- **Business Logic Layer:** This layer processes user requests and manages the application's core functionalities, including authentication, gallery management, camera operations, image editing, favorites, profile management, and theme settings.
- **Firebase Authentication & Cloud Firestore:** Firebase Authentication provides secure user login and account management, while Cloud Firestore stores user information, profile details, favorites, and application settings.
- **MediaStore / CameraX:** MediaStore is used to access photos and videos stored on the device, whereas CameraX enables image capture directly from within the application.
- **Device Photos & Videos:** This is the local storage where all photos and videos are stored. The application retrieves and displays media using MediaStore without duplicating files.
<img src="https://github.com/ritish18089/SaiketTask2/blob/main/agallery.png" height="1000px" width="1000px" >

## 🎯  Application Work Flow
<img src="https://github.com/ritish18089/SaiketTask2/blob/main/aaga.png" height="1000px" width="1000px" >

## 🧪 Testing Strategy
### Functional Testing
- User Registration
- Login
- Logout
- Gallery Loading
- Camera Functionality
- Image Editing
- Favorites
- Theme Switching

### UI Testing
- Responsive Layout
- Dark & Light Theme
- Navigation Testing
- Screen Rotation

### Integration Testing
- Firebase Authentication
- Firestore Database
- CameraX
- MediaStore

### Performance Testing
- Gallery Loading Speed
- Image Preview Performance
- RecyclerView Scrolling
- Memory Usage

### User Acceptance Testing
- Easy Navigation
- Editing Workflow
- Camera Operations
- Profile Management

## 📸 Screenshots
### 🚀 Splash Screen
<p align="center"><img src="https://github.com/ritish18089/SaiketTask2/blob/main/1.jpeg"  height="500px"></p>

### 🔐 Login Screen
<p align="center"><img src="https://github.com/ritish18089/SaiketTask2/blob/main/2.jpeg"  height="500px"></p>

### 📝 Signup Screen
<p align="center"><img src="https://github.com/ritish18089/SaiketTask2/blob/main/3.jpeg"  height="500px"></p>

### 🏠 Home Screen
<p align="center"><img src="https://github.com/ritish18089/SaiketTask2/blob/main/4.jpeg"  height="500px"></p>

### 🖼️ Gallery Screen
<p align="center"><img src="https://github.com/ritish18089/SaiketTask2/blob/main/5.jpeg"  height="500px"></p>

### 🔍 Image Preview
<p align="center"><img src="https://github.com/ritish18089/SaiketTask2/blob/main/6.jpeg"  height="500px"></p>

### ✂️ Crop Tool
<p align="center"><img src="https://github.com/ritish18089/SaiketTask2/blob/main/7.jpeg"  height="500px"></p>

### 🎚️ Adjust Tool
<p align="center"><img src="https://github.com/ritish18089/SaiketTask2/blob/main/8.jpeg"  height="500px"></p>

### 🖼️ Frame Tool
<p align="center"><img src="https://github.com/ritish18089/SaiketTask2/blob/main/9.jpeg"  height="500px"></p>

### ✏️ Markup Tool
<p align="center"><img src="https://github.com/ritish18089/SaiketTask2/blob/main/10.jpeg"  height="500px"></p>

### ⭐ Favorites Screen
<p align="center"><img src="https://github.com/ritish18089/SaiketTask2/blob/main/11.jpeg"  height="500px"></p>

### 📷 Camera Screen
<p align="center"><img src="https://github.com/ritish18089/SaiketTask2/blob/main/12.jpeg"  height="500px"></p>

### 👤 Profile Screen
<p align="center"><img src="https://github.com/ritish18089/SaiketTask2/blob/main/13.jpeg"  height="500px"></p>

### ℹ️ About App Screen
<p align="center"><img src="https://github.com/ritish18089/SaiketTask2/blob/main/14.jpeg"  height="500px"></p>

## ⚙ Installation
### Prerequisites
- Android Studio Hedgehog or above
- JDK 17
- Android SDK 34+
- Firebase Project
- google-services.json

### Steps
- **Clone the repository:** git clone https://github.com/ritish18089/SaiketTask2.git
- Open the project in Android Studio.
- Add google-services.json to the app/ folder.
- Sync Gradle.
- Build the project.
- Run the application on an emulator or Android device.

## 🎯Future Enhancements
- Cloud Backup & Synchronization
- AI-Powered Photo Enhancement
- Advanced Video Editing
- Premium Filters & Effects
- Secure Private Gallery (PIN/Fingerprint)
- One-Tap Social Media Sharing

## 📱Download APK
Click below to download the latest version of GalleryEditor
[APK File](https://github.com/ritish18089/SaiketTask2/releases/download/v1.0.0/GalleryEditor.apk)
