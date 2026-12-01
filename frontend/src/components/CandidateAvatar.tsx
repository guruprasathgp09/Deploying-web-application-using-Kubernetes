import React, { useState } from 'react';

interface CandidateAvatarProps {
  name: string;
  imageUrl?: string | null;
  categoryName?: string;
  className?: string;
}

export const CandidateAvatar: React.FC<CandidateAvatarProps> = ({
  name,
  imageUrl,
  className = 'w-20 h-20',
}) => {
  const [imgError, setImgError] = useState(false);

  const initials = name
    .split(/\s+/)
    .slice(0, 2)
    .map((w) => w.charAt(0).toUpperCase())
    .join('');

  if (!imageUrl || imgError) {
    return (
      <div
        className={`${className} flex items-center justify-center rounded-xl bg-[#F4F4F8] dark:bg-[#1E2028] border border-[#ECECF1] dark:border-[#262833] text-[#7257E8] font-semibold tracking-tight select-none`}
      >
        <span className="text-base">{initials}</span>
      </div>
    );
  }

  return (
    <div
      className={`${className} rounded-xl bg-[#F8F8FA] dark:bg-[#1E2028] border border-[#ECECF1] dark:border-[#262833] p-1.5 overflow-hidden flex items-center justify-center`}
    >
      <img
        src={imageUrl}
        alt={name}
        onError={() => setImgError(true)}
        className="w-full h-full object-contain rounded-lg"
      />
    </div>
  );
};
