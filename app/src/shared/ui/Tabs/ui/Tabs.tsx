import {Children, cloneElement, type ReactNode, useEffect, useState} from "react";
import {AnimatePresence, motion} from "framer-motion";
import {Outlet} from "react-router-dom";
import {cn} from "@heroui/react";
import {Tab} from "./Tab";

interface TabsProps {
    children: ReactNode;
    defaultValue: string;
    className?: string;
    onSelect?: (value: string) => void;
    selected?: string;
}

export const Tabs = ({children, defaultValue, className, onSelect, selected}: TabsProps) => {
    const [activeTab, setActiveTab] = useState(".$" + (selected || defaultValue));
    const [highlightStyle, setHighlightStyle] = useState({left: 0, width: 0});

    useEffect(() => {
        const activeButton = document.querySelector(`[data-key="${activeTab}"]`) as HTMLElement;

        setTimeout(() => {
            if (activeButton) {
                setHighlightStyle({
                    left: activeButton.offsetLeft,
                    width: activeButton.offsetWidth
                });
            }
        }, 0)

    }, [activeTab]);
    useEffect(() => {
        if (!selected) return;
        setActiveTab(".$" + selected);
    }, [selected]);
    const handleSelect = (key: string) => {
        setActiveTab(key);
        onSelect && onSelect(key.substring(2));
    }
    const tabs = Children.toArray(children).filter(
        (child: any) => child.type === Tab
    );

    return (


        <div className={cn("w-full", className)}>

            <div role="tablist" className="relative w-full flex">
                <div className={"absolute -bottom-[14px] sm:-bottom-[18px] w-full bg-[#3E3D3D] h-[4px] sm:h-[5px] rounded-full"}>
                    <motion.div
                        layout
                        className="absolute bg-[#F96443] h-[4px] sm:h-[5px] rounded-full"
                        animate={{
                            left: highlightStyle.left,
                            width: highlightStyle.width,
                        }}
                        transition={{
                            type: "spring",
                            stiffness: 300,
                            damping: 30,
                        }}
                    />
                </div>
                {tabs.map((tab: any) => (
                    <button
                        key={tab.key}
                        data-key={tab.key}
                        role="tab"
                        aria-selected={activeTab === tab.key}
                        aria-controls={`panel-${tab.props.value}`}
                        onClick={() => handleSelect(tab.key)}
                        className={cn(
                            "relative w-full transition-colors text-[14px] sm:text-[18px] text-small outline-none z-10 whitespace-nowrap select-none cursor-pointer text-left",
                            activeTab === tab.key
                                ? "text-[#F96443]"
                                : "text-white"
                        )}
                    >
                        {tab.props.value}
                    </button>
                ))}
            </div>

            <AnimatePresence mode="wait">
                <motion.div
                    key={location.pathname}
                    initial={{opacity: 0, y: 10}}
                    animate={{opacity: 1, y: 0}}
                    exit={{opacity: 0, y: -10}}
                    transition={{duration: 0.3}}
                    className="mt-[14px] sm:mt-[18px]"
                >
                    <div className="pt-[30px] sm:pt-[42px]">
                        {tabs.map((tab: any) =>
                            cloneElement(tab, {
                                key: tab.props.value,
                                isActive: activeTab === tab.key,
                            })
                        )}
                    </div>
                    <Outlet/>
                </motion.div>
            </AnimatePresence>
        </div>
    );
};