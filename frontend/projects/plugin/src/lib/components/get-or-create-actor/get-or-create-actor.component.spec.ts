import {ComponentFixture, TestBed} from '@angular/core/testing';
import {of, Subject} from 'rxjs';

import {GetOrCreateActorComponent} from './get-or-create-actor.component';
import {GetOrCreateActorConfig} from '../../models/get-or-create-actor-config';

describe('GetOrCreateActorComponent', () => {
    let component: GetOrCreateActorComponent;
    let fixture: ComponentFixture<GetOrCreateActorComponent>;
    let save$: Subject<void>;

    const emptyConfig = {
        naam: '',
        soortActor: '',
        objectId: '',
        codeObjecttype: '',
        codeRegister: '',
        codeSoortObjectId: '',
        resultPvName: '',
    } satisfies Partial<GetOrCreateActorConfig>;
    const validConfig = {
        naam: 'pv:naam',
        soortActor: 'medewerker',
        objectId: 'pv:email',
        codeObjecttype: 'mdw',
        codeRegister: 'gzac',
        codeSoortObjectId: 'email',
        resultPvName: 'actorUuid',
    } satisfies Partial<GetOrCreateActorConfig>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [GetOrCreateActorComponent]
        })
            .overrideTemplate(GetOrCreateActorComponent, '')
            .compileComponents();

        save$ = new Subject<void>();

        fixture = TestBed.createComponent(GetOrCreateActorComponent);
        component = fixture.componentInstance;

        component.save$ = save$;
        component.disabled$ = of(false);
        component.pluginId = 'openklant';
        component.prefillConfiguration$ = of(emptyConfig as GetOrCreateActorConfig);

        fixture.detectChanges();
    });

    afterEach(() => save$.complete());

    it('should create', () => {
        expect(component).toBeTruthy();
    });

    it('should report an incomplete configuration as invalid', () => {
        const emitted: boolean[] = [];
        component.valid.subscribe(valid => emitted.push(valid));

        component.formValueChange(emptyConfig);

        expect(emitted).toEqual([false]);
    });

    it('should report a configuration with every required field as valid', () => {
        const emitted: boolean[] = [];
        component.valid.subscribe(valid => emitted.push(valid));

        component.formValueChange(validConfig);

        expect(emitted).toEqual([true]);
    });

    it('should need the whole actoridentificator', () => {
        const emitted: boolean[] = [];
        component.valid.subscribe(valid => emitted.push(valid));

        component.formValueChange({...validConfig, codeRegister: ''});

        expect(emitted).toEqual([false]);
    });

    it('should emit the configuration on save when it is valid', () => {
        const configurations: unknown[] = [];
        component.configuration.subscribe(configuration => configurations.push(configuration));

        component.formValueChange(validConfig);
        save$.next();

        expect(configurations).toEqual([validConfig]);
    });

    it('should not emit the configuration on save when it is invalid', () => {
        const configurations: unknown[] = [];
        component.configuration.subscribe(configuration => configurations.push(configuration));

        component.formValueChange(emptyConfig);
        save$.next();

        expect(configurations).toEqual([]);
    });
});
