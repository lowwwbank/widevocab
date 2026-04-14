import ReactDOM from "react-dom/client";
import {BrowserRouter} from "react-router-dom";
import {Layout} from "./app/layout";
import "@fontsource/roboto/400.css";
import "@fontsource/roboto/500.css";
import "@fontsource/roboto/700.css";
import "@/globals.css";

ReactDOM.createRoot(document.getElementById("root")!).render(
    <BrowserRouter>
        <Layout/>
    </BrowserRouter>
);
