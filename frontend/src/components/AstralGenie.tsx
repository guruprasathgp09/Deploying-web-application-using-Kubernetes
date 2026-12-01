import React from 'react';
import { motion } from 'framer-motion';

export type GenieMood = 'idle' | 'thinking' | 'confident' | 'reveal' | 'victory' | 'learning';

interface AstralGenieProps {
  mood?: GenieMood;
  confidence?: number;
  size?: 'sm' | 'md' | 'lg';
}

/**
 * Minimalist, tasteful geometric AI emblem inspired by Linear & Stripe design systems.
 */
export const AstralGenie: React.FC<AstralGenieProps> = ({
  mood = 'idle',
  size = 'sm',
}) => {
  const boxSize =
    size === 'sm' ? 'w-9 h-9' : size === 'lg' ? 'w-12 h-12' : 'w-10 h-10';

  const statusDotColor =
    mood === 'victory'
      ? 'bg-[#16A36A]'
      : mood === 'learning'
      ? 'bg-[#DC5555]'
      : 'bg-[#7257E8]';

  return (
    <div className="inline-flex items-center gap-2.5 select-none">
      <motion.div
        animate={{
          scale: mood === 'thinking' ? [1, 1.04, 1] : 1,
        }}
        transition={{
          duration: 2.2,
          repeat: mood === 'thinking' ? Infinity : 0,
          ease: 'easeInOut',
        }}
        className={`${boxSize} relative rounded-xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] shadow-sm flex items-center justify-center`}
      >
        <svg
          viewBox="0 0 32 32"
          fill="none"
          xmlns="http://www.w3.org/2000/svg"
          className="w-5 h-5"
        >
          <rect
            x="6"
            y="6"
            width="20"
            height="20"
            rx="6"
            stroke="#7257E8"
            strokeWidth="2"
          />
          <circle cx="16" cy="16" r="4" fill="#7257E8" />
          <path
            d="M16 3V6M16 26V29M3 16H6M26 16H29"
            stroke="#7257E8"
            strokeWidth="1.75"
            strokeLinecap="round"
          />
        </svg>
        <span
          className={`absolute -bottom-0.5 -right-0.5 w-2.5 h-2.5 rounded-full border-2 border-white dark:border-[#16171D] ${statusDotColor}`}
        />
      </motion.div>
    </div>
  );
};
