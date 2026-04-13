import {heroui} from "@heroui/theme"
import tailwindScrollbar from "tailwind-scrollbar";



const colors = {
    blue: {
        //DEFAULT: "#3D46A1",
        DEFAULT: "#1E357B"
    },
    lavender: "var(--lavender)",
    black: "var(--black)",
    cream: "var(--cream)",
    white: "var(--white)",
    gray: {
        DEFAULT: "#9E9E9E",
        lite: "#CBCBCB",
        dark: "#2D2D2D",
    },
    pitch_black: "#0C0C0C",
};



/** @type {import("tailwindcss").Config} */
export default {
    content: [
        "./index.html",
        "./src/widgets/**/*.{tsx}",
        "./src/views/**/*.{ts,tsx,css}",
        "./src/shared/icons/**/*.{tsx}",
        "./src/shared/ui/**/*.{ts,tsx}",
        "./node_modules/@heroui/theme/dist/**/*.{js,ts,jsx,tsx}",
    ],
    theme: {
        extend: {
            container: {
                center: true,
                padding: {
                    DEFAULT: "1rem",
                    sm: "1.5rem",
                    md: "2rem",
                },
                screens: {
                    sm: "640px",     // Mobile (small)
                    md: "768px",     // Tablet (medium)
                    lg: "1024px",    // Laptop (large)
                    xl: "1120px",    // Desktop (extra large)
                    "2xl": "1280px", // Large desktop (2x extra large)
                },

            },
            textColor: {
                gray: {
                    "1": "#606060",
                    "2": "#E4E4E4",
                    "3": "#F1F1F1",
                    "4": "#A5A5A5",
                    "5": "#7D7D7D"
                },
                green: {
                    DEFAULT: "#43A047"
                },
                red: {
                    DEFAULT: "#FF6F61"
                },
                orange: {
                    DEFAULT: "#F96443"
                }
            }
        },
    },
    darkMode: "class",
        plugins: [
                heroui(),
                tailwindScrollbar({nocompatible: true})
        ],
}
