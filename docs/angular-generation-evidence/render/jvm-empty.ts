import {OnInit} from '@angular/core';
import {OnDestroy} from '@angular/core';
import {Component} from '@angular/core';
import {ChangeDetectionStrategy} from '@angular/core';
@Component({
	selector:'wasi-inventory',
	templateUrl:'./AngularInventory.html',
	styles: [],
	styleUrls:['./AngularInventory.scss'
],
	viewProviders:[],
	animations:[],
	providers:[],
	schemas:[],
	preserveWhitespaces:true,
	changeDetection:ChangeDetectionStrategy.Eager,
	host:{},
	imports:[],
	standalone:true
})
export class AngularInventory implements OnInit,OnDestroy
{
	count = 0;
	ngOnInit()
	{
		this.count = 1;
	}
	increment(): void { this.count++; }

	ngOnDestroy()
	{
		console.log('ANGULAR_PROBE_DESTROYED');
	}
}
