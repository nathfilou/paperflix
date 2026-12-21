import express from 'express';
import multer from 'multer';
import AdmZip from 'adm-zip';
import { spawn } from 'node:child_process';
import { mkdir, copyFile, unlink, stat } from 'node:fs/promises';
import { randomUUID } from 'node:crypto';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const ROOT = path.resolve(__dirname, '..');
const DATA_DIR = path.join(__dirname, 'data', 'jobs');
const TMP_DIR = path.join(__dirname, 'data', '_tmp');
const PAPERFLIX_CMD = path.join(ROOT, process.platform === 'win32' ? 'paperflix.cmd' : 'paperflix');

const app = express();
const upload = multer({ dest: TMP_DIR });
const jobs = new Map();

app.use(express.static(path.join(__dirname, 'public')));

app.post('/api/import', upload.single('mod'), async (req, res) => {
    if (!req.file) return res.status(400).json({ error: 'Aucun fichier' });

    const jobId = randomUUID();
    const jobDir = path.join(DATA_DIR, jobId);
    await mkdir(jobDir, { recursive: true });

    const modJar = path.join(jobDir, 'mod.jar');
    await copyFile(req.file.path, modJar);
    await unlink(req.file.path);

    jobs.set(jobId, { status: 'processing', startedAt: Date.now() });
    res.json({ jobId });

    runPipeline(jobId, jobDir, modJar).catch(err => {
        console.error('[job ' + jobId + ']', err);
        jobs.set(jobId, { status: 'error', error: err.message });
    });
});

app.get('/api/jobs/:id', (req, res) => {
    const job = jobs.get(req.params.id);
    if (!job) return res.status(404).json({ error: 'Job introuvable' });
    res.json(job);
});

app.get('/api/jobs/:id/download', async (req, res) => {
    const job = jobs.get(req.params.id);
    if (!job || job.status !== 'done') return res.status(400).json({ error: 'Pas pret' });
    const zipPath = path.join(DATA_DIR, req.params.id, 'output.zip');
    try {
        await stat(zipPath);
        res.download(zipPath, 'paperflix-' + req.params.id.substring(0, 8) + '.zip');
    } catch (e) {
        res.status(404).json({ error: 'ZIP introuvable' });
    }
});

async function runPipeline(jobId, jobDir, modJar) {
    const outDir = path.join(jobDir, 'output');
    await mkdir(outDir, { recursive: true });

    console.log('[job ' + jobId.substring(0, 8) + '] importing ' + path.basename(modJar));
    await runProcess(PAPERFLIX_CMD, ['import', modJar, '--out', outDir], ROOT);

    console.log('[job ' + jobId.substring(0, 8) + '] zipping...');
    const zip = new AdmZip();
    zip.addLocalFolder(outDir);
    zip.writeZip(path.join(jobDir, 'output.zip'));

    jobs.set(jobId, { status: 'done', finishedAt: Date.now() });
    console.log('[job ' + jobId.substring(0, 8) + '] done');
}

function runProcess(cmd, args, cwd) {
    return new Promise((resolve, reject) => {
        const proc = spawn(cmd, args, { cwd, shell: process.platform === 'win32' });
        let stdout = '', stderr = '';
        proc.stdout.on('data', d => { stdout += d; process.stdout.write(d); });
        proc.stderr.on('data', d => { stderr += d; process.stderr.write(d); });
        proc.on('close', code => {
            if (code === 0) resolve({ stdout, stderr });
            else reject(new Error('Exit ' + code + ': ' + (stderr || stdout).slice(-500)));
        });
        proc.on('error', reject);
    });
}

await mkdir(DATA_DIR, { recursive: true });
await mkdir(TMP_DIR, { recursive: true });

const PORT = process.env.PORT || 7070;
app.listen(PORT, () => {
    console.log('Paperflix web: http://localhost:' + PORT);
    console.log('CLI: ' + PAPERFLIX_CMD);
});