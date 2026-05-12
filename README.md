# Namma-Mela (National Pride) — Drama Company Digital Box-Office

Namma-Mela is a bold, modern Android application designed to bridge the digital gap in India's traditional rural theater sector (Company Nataka). Village fairs (Melas) host vibrant drama troupes that draw massive audiences, yet they rely on antiquated ticketing methods that lead to financial loss and customer disappointment. This project introduces professional, digital event management to traditional art forms, eliminating social friction for rural theater enthusiasts.

Built using Jetpack Compose, Room DB, and Generative AI, Namma-Mela provides an immersive, offline-first, and highly accessible user experience for both theater managers and local communities.



## Core Features & User Flow

* 🎭 Tonight's Play: Displays dynamic digital posters, titles, play durations, and showtimes using high-performance image loading.
* 👥 Cast List:** Offers a visual lineup highlighting the lead actors, comedians, and singers for the evening's performance.
* 💺 Grid-Based Seat Map:** A robust, state-managed grid layout that allows users to view live row availability and simulate seat reservations instantly.
* 🗣️ Fan Wall:** A community interaction space where audience members can leave "Applause" (comments) and feedback for the performing artists after the curtains close.



## Tech Stack & Architecture

The application is built using the recommended **MVVM (Model-View-ViewModel)** architecture pattern and follows modern Android development best practices:

* UI Framework:Jetpack Compose — Utilizes a declarative paradigm to build a highly responsive, custom-themed UI.
* State Management: Employs `StateFlow` and `ViewModel` architecture components to handle configuration changes smoothly and ensure the **Seat Map** updates instantly upon reservation.
* Local Persistence:Room Database — Provides robust, offline-first data integrity to log seat booking statuses, play data, and user feedback locally.
* Image Loading:Glide — Integrated seamlessly to handle image caching and memory optimization for dynamic drama posters and artist profiles.
* GenAI Capabilities: Powered by advanced language models to automatically generate localized play descriptions, format traditional poetic synopses for theater managers, and monitor Fan Wall safety.



## Design Philosophy: Theatrical & Bold

To match the vibrant energy of a live theater atmosphere, the UI breaks away from standard minimalist designs:
* High-Contrast Palette: Deep stage reds, dramatic blacks, and premium gold accents mimic the experience of looking at a physical stage curtain.
* One-Handed Ergonomics: Accessible layouts optimized for ease of use under varied lighting conditions in rural environments.
* Clear Seat Indicators: Direct color states (`AVAILABLE`, `SELECTED`, `SOLD`) to ensure clarity for all tech-literacy levels.



## Impact Goals

1. Cultural Economy: Revitalizing and strengthening the traditional theater industry by keeping it relevant in a digital world.
2. Digital Management: Introducing structured, transparent technical solutions to a historically unorganized art sector.
3. Community Entertainment: Democratizing digital accessibility, ensuring rural theatergoers have reliable access to cultural events without the risk of sold-out travel.
