# Many Hats

A visual to-do desk for people who wear many hats. Every role gets its own colour and shape; there's a Today view with a single "doing now" card and focus timer, a week calendar, a people list (who to reply to, who to meet), insights, and a brain-dump inbox. Built with ADHD brains in mind.

## Use it

- **On the web, iPhone or laptop:** open https://roger6767-09.github.io/many-hats/ and create an account. To add it to your home screen, use your browser's *Add to Home screen* or *Install* option.
- **On Android:** download [ManyHats.apk](https://github.com/Roger6767-09/many-hats/releases/latest/download/ManyHats.apk) on your phone and open it. Android will ask you to allow installs from your browser the first time. Then long-press your home screen → **Widgets** → **Many Hats** for the dashboard widget.

Your tasks are private to your account (row-level security in Supabase) and sync across every device you sign in on. You can also use it without an account, on one device.

## How it's built

- `web/index.html` is the whole app (HTML, CSS and JavaScript in one file). `web/config.js` holds the public Supabase project address and publishable key.
- `android/` wraps the same page in a full-screen app and adds a home-screen widget (`DeskWidget.java`).
- Every push to `main` runs `.github/workflows/build.yml`, which builds the APK into **Releases → latest** and publishes the web app to GitHub Pages.
