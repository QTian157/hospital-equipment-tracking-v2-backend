import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
import { fileURLToPath, URL } from 'node:url';

export default defineConfig({
    plugins: [react()],
    resolve: {
        alias: {
            '@classes': fileURLToPath(new URL('./src/classes', import.meta.url)),
            '@components': fileURLToPath(new URL('./src/components', import.meta.url)),
            '@config': fileURLToPath(new URL('./src/config', import.meta.url)),
            '@context': fileURLToPath(new URL('./src/context', import.meta.url)),
            '@hooks': fileURLToPath(new URL('./src/hooks', import.meta.url)),
            '@services': fileURLToPath(new URL('./src/services', import.meta.url)),
            '@shared': fileURLToPath(new URL('./src/shared', import.meta.url)),
        },
    },
});