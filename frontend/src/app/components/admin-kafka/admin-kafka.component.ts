import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { TransferenciaService } from '../../services/transferencia.service';

@Component({
  selector: 'app-admin-kafka',
  standalone: true,
  imports: [CommonModule, RouterModule, FormsModule],
  templateUrl: './admin-kafka.component.html',
  styleUrls: ['./admin-kafka.component.css']
})
export class AdminKafkaComponent implements OnInit {
  topicos: any[] = [];
  consumerGroups: string[] = [];
  mensajeConsola: string[] = [];
  procesando: boolean = false;

  // Formulario para crear tópicos
  nombreTopicoInput: string = '';
  particionesInput: number = 3;
  replicasInput: number = 2;
  retencionMsInput: string = '604800000';

  constructor(private transferenciaService: TransferenciaService) {}

  ngOnInit() {
    this.cargarDatosCluster();
  }

  cargarDatosCluster() {
    this.transferenciaService.listarTopicosKafka().subscribe({
      next: (data) => {
        this.topicos = data;
        this.logConsola(`Clúster sincronizado: ${data.length} tópicos activos.`);
      },
      error: (err) => this.logConsola(`ERROR al listar tópicos: ${err.message}`)
    });

    this.transferenciaService.listarConsumerGroupsKafka().subscribe({
      next: (groups) => {
        this.consumerGroups = groups;
      },
      error: (err) => this.logConsola(`ERROR al listar consumer groups: ${err.message}`)
    });
  }

  crearTopico() {
    if (!this.nombreTopicoInput.trim()) return;
    this.procesando = true;
    const payload = {
      nombre: this.nombreTopicoInput.trim(),
      particiones: this.particionesInput,
      replicas: this.replicasInput,
      retencionMs: this.retencionMsInput
    };

    this.transferenciaService.crearTopicoKafka(payload).subscribe({
      next: (resp) => {
        this.procesando = false;
        this.logConsola(`ÉXITO: ${resp}`);
        this.nombreTopicoInput = '';
        this.cargarDatosCluster();
      },
      error: (err) => {
        this.procesando = false;
        this.logConsola(`ERROR al crear tópico: ${err.error || err.message}`);
      }
    });
  }

  eliminarTopico(nombre: string) {
    if (!confirm(`¿Seguro que deseas eliminar el tópico '${nombre}'?`)) return;
    this.transferenciaService.eliminarTopicoKafka(nombre).subscribe({
      next: (resp) => {
        this.logConsola(`ÉXITO: ${resp}`);
        this.cargarDatosCluster();
      },
      error: (err) => this.logConsola(`ERROR al eliminar tópico: ${err.error || err.message}`)
    });
  }

  ejecutarPruebaDlt() {
    this.procesando = true;
    this.transferenciaService.probarDltKafka().subscribe({
      next: (resp) => {
        this.procesando = false;
        this.logConsola(`ÉXITO (DLT): ${resp}`);
      },
      error: (err) => {
        this.procesando = false;
        this.logConsola(`ERROR en prueba DLT: ${err.error || err.message}`);
      }
    });
  }

  private logConsola(texto: string) {
    this.mensajeConsola.unshift(`[${new Date().toLocaleTimeString()}] ${texto}`);
  }
}
