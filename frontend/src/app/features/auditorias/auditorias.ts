import { Component, inject, signal, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DatePipe } from '@angular/common';
import { Observable, finalize } from 'rxjs';

import { AuditoriaService } from '../../core/services/auditoria.service';
import { Auditoria } from '../../core/models/auditoria.model';

@Component({
    selector: 'app-auditorias',
    imports: [FormsModule, DatePipe],
    templateUrl: './auditorias.html',
    styleUrl: './auditorias.scss'
})
export class Auditorias implements OnInit {

    private readonly auditoriaService = inject(AuditoriaService);

    readonly auditorias = signal<Auditoria[]>([]);

    readonly seleccionada = signal<Auditoria | null>(null);

    readonly error = signal('');
    readonly cargando = signal(false);

    entidad = '';
    entidadId: number | null = null;

    ngOnInit(): void {
        this.consultarTodos();
    }

    consultarTodos(): void {

        this.consultar(
            this.auditoriaService.consultarTodos()
        );
    }

    buscar(): void {

        if (!this.entidad.trim()
            || this.entidadId === null
            || !Number.isInteger(this.entidadId)
            || this.entidadId <= 0) {

            this.error.set('Ingresa una entidad y un ID valido');
            return;
        }

        this.consultar(
            this.auditoriaService.consultarPorEntidad(
                this.entidad.trim(),
                this.entidadId
            )
        );
    }

    limpiar(): void {

        this.entidad = '';
        this.entidadId = null;
        this.seleccionada.set(null);

        this.consultarTodos();
    }

    verDetalle(auditoria: Auditoria): void {

        this.seleccionada.set(auditoria);
    }

    formatearValor(valor: string | null): string {

        if (valor === null || valor === undefined) {
            return 'Sin informacion';
        }

        try {

            return JSON.stringify(
                JSON.parse(valor),
                null,
                2
            );

        } catch {

            return valor;

        }
    }

    private consultar(
        peticion: Observable<Auditoria[]>
    ): void {

        if (this.cargando()) {
            return;
        }

        this.error.set('');
        this.cargando.set(true);

        peticion.pipe(
            finalize(() => this.cargando.set(false))
        ).subscribe({

            next: datos => {
                this.auditorias.set(datos);
                this.seleccionada.set(null);
            },

            error: err => {

                this.error.set(
                    err.error?.mensaje
                    || 'No fue posible consultar las auditorias'
                );

            }

        });
    }
}