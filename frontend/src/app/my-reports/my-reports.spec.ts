import { ComponentFixture, TestBed } from '@angular/core/testing';
import { MyReports } from './my-reports';

describe('MyReports', () => {
  let component: MyReports;
  let fixture: ComponentFixture<MyReports>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [MyReports],
    }).compileComponents();

    fixture = TestBed.createComponent(MyReports);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
