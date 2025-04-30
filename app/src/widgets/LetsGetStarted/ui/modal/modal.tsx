import { motion, AnimatePresence } from 'framer-motion';
import React from 'react';

type ModalProps = {
  isOpen: boolean;
  onClose: () => void;
  children: React.ReactNode;
};

export const Modal: React.FC<ModalProps> = ({ isOpen, onClose, children }) => {
  return (
    <AnimatePresence>
      {isOpen && (
        <>
          <motion.div
            className="fixed inset-0 bg-black/50 z-40"
            initial={{ opacity: 0 }}
            animate={{ opacity: 1 }}
            exit={{ opacity: 0 }}
          />

          <motion.div
            className="fixed inset-0 z-50 flex items-center justify-center"
            initial={{ opacity: 0, scale: 0.95 }}
            animate={{ opacity: 1, scale: 1 }}
            exit={{ opacity: 0, scale: 0.95 }}
            onClick={onClose}
          >
            <div
              className="bg-[#1D1A1A] rounded-xl shadow-xl px-[30px] py-[50px] max-w-md w-full relative  overflow-y-auto max-w-[80wh] max-h-[80vh]"
              onClick={(e) => e.stopPropagation()} 
            >
              <button
                onClick={onClose}
                className="absolute top-3 right-3 text-[#D1D1D1] cursor-pointer"
              >
                ✕
              </button>
              {children}
            </div>
          </motion.div>
        </>
      )}
    </AnimatePresence>
  );
};